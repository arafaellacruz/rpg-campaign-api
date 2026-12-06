package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.CharacterType;
import br.edu.rpg.model.Mage;
import br.edu.rpg.model.PlayerCharacter;
import br.edu.rpg.model.Rogue;
import br.edu.rpg.model.Warrior;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PlayerCharacterRepository extends CrudRepository<PlayerCharacter> {

    public PlayerCharacterRepository(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String tableName() {
        return "game_character";
    }

    @Override
    protected List<String> columns() {
        return List.of("name", "level", "hit_points", "player_name", "campaign_id", "type",
                "strength", "equipped_weapon", "mana_points", "magic_school", "stealth_points");
    }

    @Override
    protected void bindFields(PreparedStatement statement, PlayerCharacter character) throws SQLException {
        statement.setString(1, character.getName());
        statement.setInt(2, character.getLevel());
        statement.setInt(3, character.getHitPoints());
        statement.setString(4, character.getPlayerName());
        statement.setLong(5, character.getCampaignId());
        statement.setString(6, character.getType().name());

        // Single table for the three subclasses: first every subclass column is NULL,
        // then each subclass fills only its own columns.
        for (int index = 7; index <= 11; index++) {
            statement.setObject(index, null);
        }
        switch (character) {
            case Warrior warrior -> {
                statement.setInt(7, warrior.getStrength());
                statement.setString(8, warrior.getEquippedWeapon());
            }
            case Mage mage -> {
                statement.setInt(9, mage.getManaPoints());
                statement.setString(10, mage.getMagicSchool());
            }
            case Rogue rogue -> statement.setInt(11, rogue.getStealthPoints());
        }
    }

    @Override
    protected PlayerCharacter mapRow(ResultSet rs) throws SQLException {
        String name = rs.getString("name");
        int level = rs.getInt("level");
        int hitPoints = rs.getInt("hit_points");
        String playerName = rs.getString("player_name");
        Long campaignId = rs.getLong("campaign_id");

        PlayerCharacter character = switch (CharacterType.valueOf(rs.getString("type"))) {
            case WARRIOR -> new Warrior(name, level, hitPoints, playerName, campaignId,
                    rs.getInt("strength"), rs.getString("equipped_weapon"));
            case MAGE -> new Mage(name, level, hitPoints, playerName, campaignId,
                    rs.getInt("mana_points"), rs.getString("magic_school"));
            case ROGUE -> new Rogue(name, level, hitPoints, playerName, campaignId,
                    rs.getInt("stealth_points"));
        };
        character.setId(rs.getLong("id"));
        return character;
    }

    public List<PlayerCharacter> findByCampaignId(Long campaignId) {
        return queryList("SELECT * FROM game_character WHERE campaign_id = ? ORDER BY id",
                statement -> statement.setLong(1, campaignId), this::mapRow);
    }
}
