package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.Item;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ItemRepositoryH2 extends AbstractJdbcRepository<Item> implements ItemRepository {

    public ItemRepositoryH2(DatabaseManager database) {
        super(database);
    }

    @Override
    protected String tableName() {
        return "item";
    }

    @Override
    protected List<String> columns() {
        return List.of("name", "type", "rarity", "gold_value");
    }

    @Override
    protected int bindFields(PreparedStatement statement, Item item) throws SQLException {
        statement.setString(1, item.getName());
        statement.setString(2, item.getType());
        statement.setString(3, item.getRarity());
        statement.setInt(4, item.getGoldValue());
        return 5;
    }

    @Override
    protected Item mapRow(ResultSet rs) throws SQLException {
        Item item = new Item(rs.getString("name"), rs.getString("type"), rs.getString("rarity"), rs.getInt("gold_value"));
        item.setId(rs.getLong("id"));
        return item;
    }
}
