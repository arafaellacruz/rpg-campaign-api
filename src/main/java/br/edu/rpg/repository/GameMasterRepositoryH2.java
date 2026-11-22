package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.GameMaster;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class GameMasterRepositoryH2 extends AbstractJdbcRepository<GameMaster> implements GameMasterRepository {

    public GameMasterRepositoryH2(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String tableName() {
        return "game_master";
    }

    @Override
    protected List<String> columns() {
        return List.of("name", "email", "years_of_experience");
    }

    @Override
    protected int bindFields(PreparedStatement statement, GameMaster master) throws SQLException {
        statement.setString(1, master.getName());
        statement.setString(2, master.getEmail());
        statement.setInt(3, master.getYearsOfExperience());
        return 4;
    }

    @Override
    protected GameMaster mapRow(ResultSet rs) throws SQLException {
        GameMaster master = new GameMaster(rs.getString("name"), rs.getString("email"), rs.getInt("years_of_experience"));
        master.setId(rs.getLong("id"));
        return master;
    }
}
