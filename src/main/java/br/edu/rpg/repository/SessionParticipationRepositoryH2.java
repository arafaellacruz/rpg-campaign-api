package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.CharacterRanking;
import br.edu.rpg.model.SessionParticipation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SessionParticipationRepositoryH2 extends JdbcSupport implements SessionParticipationRepository {

    public SessionParticipationRepositoryH2(DatabaseManager database) {
        super(database);
    }

    @Override
    public SessionParticipation insert(SessionParticipation p) {
        execute("INSERT INTO session_participation (session_id, character_id, xp_earned, attended) VALUES (?, ?, ?, ?)",
                statement -> {
                    statement.setLong(1, p.getSessionId());
                    statement.setLong(2, p.getCharacterId());
                    statement.setInt(3, p.getXpEarned());
                    statement.setBoolean(4, p.isAttended());
                });
        return p;
    }

    @Override
    public boolean update(SessionParticipation p) {
        return execute("UPDATE session_participation SET xp_earned = ?, attended = ? WHERE session_id = ? AND character_id = ?",
                statement -> {
                    statement.setInt(1, p.getXpEarned());
                    statement.setBoolean(2, p.isAttended());
                    statement.setLong(3, p.getSessionId());
                    statement.setLong(4, p.getCharacterId());
                }) > 0;
    }

    @Override
    public Optional<SessionParticipation> find(Long sessionId, Long characterId) {
        return queryOne("SELECT * FROM session_participation WHERE session_id = ? AND character_id = ?",
                statement -> {
                    statement.setLong(1, sessionId);
                    statement.setLong(2, characterId);
                }, this::mapRow);
    }

    @Override
    public List<SessionParticipation> findBySessionId(Long sessionId) {
        return queryList("SELECT * FROM session_participation WHERE session_id = ? ORDER BY character_id",
                statement -> statement.setLong(1, sessionId), this::mapRow);
    }

    @Override
    public List<SessionParticipation> findByCharacterId(Long characterId) {
        return queryList("SELECT * FROM session_participation WHERE character_id = ? ORDER BY session_id",
                statement -> statement.setLong(1, characterId), this::mapRow);
    }

    @Override
    public boolean delete(Long sessionId, Long characterId) {
        return execute("DELETE FROM session_participation WHERE session_id = ? AND character_id = ?",
                statement -> {
                    statement.setLong(1, sessionId);
                    statement.setLong(2, characterId);
                }) > 0;
    }

    @Override
    public List<CharacterRanking> findLeaderboardByCampaignId(Long campaignId) {
        String sql = """
                SELECT c.id, c.name,
                       COALESCE(SUM(sp.xp_earned), 0) AS total_xp,
                       COALESCE(SUM(CASE WHEN sp.attended THEN 1 ELSE 0 END), 0) AS sessions_attended
                FROM game_character c
                LEFT JOIN session_participation sp ON sp.character_id = c.id
                WHERE c.campaign_id = ?
                GROUP BY c.id, c.name
                ORDER BY total_xp DESC, c.name ASC
                """;
        return queryList(sql, statement -> statement.setLong(1, campaignId),
                rs -> new CharacterRanking(rs.getLong("id"), rs.getString("name"),
                        rs.getLong("total_xp"), rs.getLong("sessions_attended")));
    }

    private SessionParticipation mapRow(ResultSet rs) throws SQLException {
        return new SessionParticipation(rs.getLong("session_id"), rs.getLong("character_id"),
                rs.getInt("xp_earned"), rs.getBoolean("attended"));
    }
}
