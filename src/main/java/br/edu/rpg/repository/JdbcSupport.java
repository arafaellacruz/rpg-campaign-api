package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.exception.ConflictException;
import br.edu.rpg.exception.DatabaseException;
import br.edu.rpg.exception.ValidationException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class JdbcSupport {

    private final DatabaseManager database;

    protected JdbcSupport(DatabaseManager database) {
        this.database = database;
    }

    protected <R> List<R> queryList(String sql, StatementBinder binder, RowMapper<R> mapper) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<R> result = new ArrayList<>();
                while (resultSet.next()) {
                    result.add(mapper.map(resultSet));
                }
                return result;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    protected <R> Optional<R> queryOne(String sql, StatementBinder binder, RowMapper<R> mapper) {
        return queryList(sql, binder, mapper).stream().findFirst();
    }

    protected int execute(String sql, StatementBinder binder) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    protected long insertAndReturnKey(String sql, StatementBinder binder) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            binder.bind(statement);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("The database did not return the generated id", null);
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    protected static void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    protected static void setNullableString(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    /** SQL state class 23 = integrity constraint violation, answered as 409/400 instead of 500. */
    private RuntimeException translate(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        return switch (state) {
            case "23503", "23505" -> new ConflictException(
                    "The operation violates a data integrity rule (duplicate value or related records exist)");
            case "23502", "23513" -> new ValidationException("A value was rejected by a database constraint");
            default -> new DatabaseException("Database error: " + e.getMessage(), e);
        };
    }
}
