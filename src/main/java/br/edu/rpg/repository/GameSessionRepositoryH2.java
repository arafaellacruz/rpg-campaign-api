package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.GameSession;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class GameSessionRepositoryH2 extends AbstractJdbcRepository<GameSession> implements GameSessionRepository {

    public GameSessionRepositoryH2(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String tableName() {
        return "game_session";
    }

    @Override
    protected List<String> columns() {
        return List.of("campaign_id", "session_number", "session_date", "story_summary", "duration_minutes");
    }

    @Override
    protected int bindFields(PreparedStatement statement, GameSession session) throws SQLException {
        statement.setLong(1, session.getCampaignId());
        statement.setInt(2, session.getNumber());
        statement.setObject(3, session.getDate());
        setNullableString(statement, 4, session.getStorySummary());
        statement.setInt(5, session.getDurationMinutes());
        return 6;
    }

    @Override
    protected GameSession mapRow(ResultSet rs) throws SQLException {
        GameSession session = new GameSession(
                rs.getLong("campaign_id"),
                rs.getInt("session_number"),
                rs.getObject("session_date", LocalDate.class),
                rs.getString("story_summary"),
                rs.getInt("duration_minutes"));
        session.setId(rs.getLong("id"));
        return session;
    }

    @Override
    public List<GameSession> findByCampaignId(Long campaignId) {
        return queryList("SELECT * FROM game_session WHERE campaign_id = ? ORDER BY session_number",
                statement -> statement.setLong(1, campaignId), this::mapRow);
    }
}
