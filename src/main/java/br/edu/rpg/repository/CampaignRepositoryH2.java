package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.Campaign;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CampaignRepositoryH2 extends AbstractJdbcRepository<Campaign> implements CampaignRepository {

    public CampaignRepositoryH2(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String tableName() {
        return "campaign";
    }

    @Override
    protected List<String> columns() {
        return List.of("name", "game_system", "start_date", "game_master_id");
    }

    @Override
    protected int bindFields(PreparedStatement statement, Campaign campaign) throws SQLException {
        statement.setString(1, campaign.getName());
        statement.setString(2, campaign.getGameSystem());
        statement.setObject(3, campaign.getStartDate());
        statement.setLong(4, campaign.getGameMasterId());
        return 5;
    }

    @Override
    protected Campaign mapRow(ResultSet rs) throws SQLException {
        Campaign campaign = new Campaign(
                rs.getString("name"),
                rs.getString("game_system"),
                rs.getObject("start_date", LocalDate.class),
                rs.getLong("game_master_id"));
        campaign.setId(rs.getLong("id"));
        return campaign;
    }

    @Override
    public List<Campaign> findByGameMasterId(Long gameMasterId) {
        return queryList("SELECT * FROM campaign WHERE game_master_id = ? ORDER BY id",
                statement -> statement.setLong(1, gameMasterId), this::mapRow);
    }
}
