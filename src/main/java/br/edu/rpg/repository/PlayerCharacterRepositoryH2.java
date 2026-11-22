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

public class PlayerCharacterRepositoryH2 extends AbstractJdbcRepository<PlayerCharacter>
        implements PlayerCharacterRepository {

    public PlayerCharacterRepositoryH2(DatabaseManager database) {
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
    protected int bindFields(PreparedStatement statement, PlayerCharacter character) throws SQLException {
        statement.setString(1, character.getName());
        statement.setInt(2, character.getLevel());
        statement.setInt(3, character.getHitPoints());
        statement.setString(4, character.getPlayerName());
        statement.setLong(5, character.getCampaignId());
        statement.setString(6, character.getType().name());

        // Columns of the other subclasses stay NULL.
        Integer strength = null;
        String weapon = null;
        Integer mana = null;
        String school = null;
        Integer stealth = null;
        switch (character) {
            case Warrior warrior -> {
                strength = warrior.getStrength();
                weapon = warrior.getEquippedWeapon();
            }
            case Mage mage -> {
                mana = mage.getManaPoints();
                school = mage.getMagicSchool();
            }
            case Rogue rogue -> stealth = rogue.getStealthPoints();
        }
        setNullableInt(statement, 7, strength);
        setNullableString(statement, 8, weapon);
        setNullableInt(statement, 9, mana);
        setNullableString(statement, 10, school);
        setNullableInt(statement, 11, stealth);
        return 12;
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

    @Override
    public List<PlayerCharacter> findByCampaignId(Long campaignId) {
        return queryList("SELECT * FROM game_character WHERE campaign_id = ? ORDER BY id",
                statement -> statement.setLong(1, campaignId), this::mapRow);
    }
}
