package br.edu.rpg.repository;

import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.model.InventoryEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class InventoryRepositoryH2 extends JdbcSupport implements InventoryRepository {

    public InventoryRepositoryH2(DatabaseManager database) {
        super(database);
    }

    @Override
    public InventoryEntry insert(InventoryEntry e) {
        execute("INSERT INTO inventory_entry (character_id, item_id, quantity, equipped) VALUES (?, ?, ?, ?)",
                statement -> {
                    statement.setLong(1, e.getCharacterId());
                    statement.setLong(2, e.getItemId());
                    statement.setInt(3, e.getQuantity());
                    statement.setBoolean(4, e.isEquipped());
                });
        return e;
    }

    @Override
    public boolean update(InventoryEntry e) {
        return execute("UPDATE inventory_entry SET quantity = ?, equipped = ? WHERE character_id = ? AND item_id = ?",
                statement -> {
                    statement.setInt(1, e.getQuantity());
                    statement.setBoolean(2, e.isEquipped());
                    statement.setLong(3, e.getCharacterId());
                    statement.setLong(4, e.getItemId());
                }) > 0;
    }

    @Override
    public Optional<InventoryEntry> find(Long characterId, Long itemId) {
        return queryOne("SELECT * FROM inventory_entry WHERE character_id = ? AND item_id = ?",
                statement -> {
                    statement.setLong(1, characterId);
                    statement.setLong(2, itemId);
                }, this::mapRow);
    }

    @Override
    public List<InventoryEntry> findByCharacterId(Long characterId) {
        return queryList("SELECT * FROM inventory_entry WHERE character_id = ? ORDER BY item_id",
                statement -> statement.setLong(1, characterId), this::mapRow);
    }

    @Override
    public boolean delete(Long characterId, Long itemId) {
        return execute("DELETE FROM inventory_entry WHERE character_id = ? AND item_id = ?",
                statement -> {
                    statement.setLong(1, characterId);
                    statement.setLong(2, itemId);
                }) > 0;
    }

    private InventoryEntry mapRow(ResultSet rs) throws SQLException {
        return new InventoryEntry(rs.getLong("character_id"), rs.getLong("item_id"),
                rs.getInt("quantity"), rs.getBoolean("equipped"));
    }
}
