package br.edu.rpg.mapper;

import br.edu.rpg.dto.CampaignDto;
import br.edu.rpg.dto.CampaignSummaryDto;
import br.edu.rpg.dto.CharacterDto;
import br.edu.rpg.dto.CharacterRankingDto;
import br.edu.rpg.dto.DamageDto;
import br.edu.rpg.dto.GameMasterDto;
import br.edu.rpg.dto.GameSessionDto;
import br.edu.rpg.dto.InventoryEntryDto;
import br.edu.rpg.dto.ItemDto;
import br.edu.rpg.dto.MageDto;
import br.edu.rpg.dto.ParticipationDto;
import br.edu.rpg.dto.RogueDto;
import br.edu.rpg.dto.WarriorDto;
import br.edu.rpg.model.Campaign;
import br.edu.rpg.model.CampaignSummary;
import br.edu.rpg.model.CharacterRanking;
import br.edu.rpg.model.GameMaster;
import br.edu.rpg.model.GameSession;
import br.edu.rpg.model.InventoryEntry;
import br.edu.rpg.model.Item;
import br.edu.rpg.model.Mage;
import br.edu.rpg.model.PlayerCharacter;
import br.edu.rpg.model.Rogue;
import br.edu.rpg.model.SessionParticipation;
import br.edu.rpg.model.Warrior;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static GameMasterDto toDto(GameMaster m) {
        return new GameMasterDto(m.getId(), m.getName(), m.getEmail(), m.getYearsOfExperience());
    }

    public static GameMaster toModel(GameMasterDto dto) {
        return new GameMaster(dto.name(), dto.email(), dto.yearsOfExperience());
    }

    public static CampaignDto toDto(Campaign c) {
        return new CampaignDto(c.getId(), c.getName(), c.getGameSystem(), c.getStartDate(), c.getGameMasterId());
    }

    public static Campaign toModel(CampaignDto dto) {
        return new Campaign(dto.name(), dto.gameSystem(), dto.startDate(), dto.gameMasterId());
    }

    public static GameSessionDto toDto(GameSession s) {
        return new GameSessionDto(s.getId(), s.getCampaignId(), s.getNumber(), s.getDate(),
                s.getStorySummary(), s.getDurationMinutes());
    }

    public static GameSession toModel(GameSessionDto dto) {
        return new GameSession(dto.campaignId(), dto.number(), dto.date(), dto.storySummary(), dto.durationMinutes());
    }

    public static ItemDto toDto(Item i) {
        return new ItemDto(i.getId(), i.getName(), i.getType(), i.getRarity(), i.getGoldValue());
    }

    public static Item toModel(ItemDto dto) {
        return new Item(dto.name(), dto.type(), dto.rarity(), dto.goldValue());
    }

    public static CharacterDto toDto(PlayerCharacter character) {
        return switch (character) {
            case Warrior w -> new WarriorDto(w.getId(), w.getName(), w.getLevel(), w.getHitPoints(),
                    w.getPlayerName(), w.getCampaignId(), w.getStrength(), w.getEquippedWeapon());
            case Mage m -> new MageDto(m.getId(), m.getName(), m.getLevel(), m.getHitPoints(),
                    m.getPlayerName(), m.getCampaignId(), m.getManaPoints(), m.getMagicSchool());
            case Rogue r -> new RogueDto(r.getId(), r.getName(), r.getLevel(), r.getHitPoints(),
                    r.getPlayerName(), r.getCampaignId(), r.getStealthPoints());
        };
    }

    public static PlayerCharacter toModel(CharacterDto dto) {
        return switch (dto) {
            case WarriorDto w -> new Warrior(w.name(), w.level(), w.hitPoints(), w.playerName(),
                    w.campaignId(), w.strength(), w.equippedWeapon());
            case MageDto m -> new Mage(m.name(), m.level(), m.hitPoints(), m.playerName(),
                    m.campaignId(), m.manaPoints(), m.magicSchool());
            case RogueDto r -> new Rogue(r.name(), r.level(), r.hitPoints(), r.playerName(),
                    r.campaignId(), r.stealthPoints());
        };
    }

    public static DamageDto toDamageDto(PlayerCharacter character) {
        return new DamageDto(character.getId(), character.getName(), character.getType().name(),
                character.calculateDamage(), character.specialAbility(), character.describe());
    }

    public static ParticipationDto toDto(SessionParticipation p) {
        return new ParticipationDto(p.getSessionId(), p.getCharacterId(), p.getXpEarned(), p.isAttended());
    }

    /** The session id comes from the URL; missing xpEarned defaults to 0 and missing attended to true. */
    public static SessionParticipation toModel(Long sessionId, Long characterId, ParticipationDto dto) {
        int xp = dto.xpEarned() == null ? 0 : dto.xpEarned();
        boolean attended = dto.attended() == null || dto.attended();
        return new SessionParticipation(sessionId, characterId, xp, attended);
    }

    public static InventoryEntryDto toDto(InventoryEntry e) {
        return new InventoryEntryDto(e.getCharacterId(), e.getItemId(), e.getQuantity(), e.isEquipped());
    }

    /** The character id comes from the URL; missing quantity defaults to 1 and missing equipped to false. */
    public static InventoryEntry toModel(Long characterId, Long itemId, InventoryEntryDto dto) {
        int quantity = dto.quantity() == null ? 1 : dto.quantity();
        boolean equipped = dto.equipped() != null && dto.equipped();
        return new InventoryEntry(characterId, itemId, quantity, equipped);
    }

    public static CharacterRankingDto toDto(CharacterRanking r) {
        return new CharacterRankingDto(r.characterId(), r.characterName(), r.totalXp(), r.sessionsAttended());
    }

    public static CampaignSummaryDto toDto(CampaignSummary s) {
        return new CampaignSummaryDto(s.campaignId(), s.campaignName(), s.sessionCount(), s.totalPlayMinutes(),
                s.characterCount(), s.totalXpAwarded());
    }
}
