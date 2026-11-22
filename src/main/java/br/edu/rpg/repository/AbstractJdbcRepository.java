package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.model.BaseEntity;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public abstract class AbstractJdbcRepository<T extends BaseEntity> extends JdbcSupport implements Repository<T, Long> {

    protected AbstractJdbcRepository(DatabaseManager database) {
        super(database);
    }

    protected abstract String tableName();

    /** Column names (without id), in the same order used by {@link #bindFields}. */
    protected abstract List<String> columns();

    /** Binds the entity fields starting at index 1 and returns the next free index. */
    protected abstract int bindFields(PreparedStatement statement, T entity) throws SQLException;

    protected abstract T mapRow(ResultSet resultSet) throws SQLException;

    @Override
    public T save(T entity) {
        if (entity.getId() == null) {
            long id = insertAndReturnKey(insertSql(), statement -> bindFields(statement, entity));
            entity.setId(id);
        } else {
            int rows = execute(updateSql(), statement -> {
                int next = bindFields(statement, entity);
                statement.setLong(next, entity.getId());
            });
            if (rows == 0) {
                throw new NotFoundException("Record " + entity.getId() + " not found in " + tableName());
            }
        }
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) {
        return queryOne("SELECT * FROM " + tableName() + " WHERE id = ?", statement -> statement.setLong(1, id), this::mapRow);
    }

    @Override
    public List<T> findAll() {
        return queryList("SELECT * FROM " + tableName() + " ORDER BY id", statement -> { }, this::mapRow);
    }

    @Override
    public boolean deleteById(Long id) {
        return execute("DELETE FROM " + tableName() + " WHERE id = ?", statement -> statement.setLong(1, id)) > 0;
    }

    @Override
    public boolean existsById(Long id) {
        return queryOne("SELECT id FROM " + tableName() + " WHERE id = ?",
                statement -> statement.setLong(1, id), resultSet -> resultSet.getLong("id")).isPresent();
    }

    private String insertSql() {
        List<String> columns = columns();
        String placeholders = String.join(", ", columns.stream().map(column -> "?").toList());
        return "INSERT INTO " + tableName() + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";
    }

    private String updateSql() {
        String assignments = String.join(", ", columns().stream().map(column -> column + " = ?").toList());
        return "UPDATE " + tableName() + " SET " + assignments + " WHERE id = ?";
    }
}
