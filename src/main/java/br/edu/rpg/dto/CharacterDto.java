package br.edu.rpg.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = WarriorDto.class, name = "WARRIOR"),
        @JsonSubTypes.Type(value = MageDto.class, name = "MAGE"),
        @JsonSubTypes.Type(value = RogueDto.class, name = "ROGUE")
})
public sealed interface CharacterDto permits WarriorDto, MageDto, RogueDto {

    Long id();

    String name();

    int level();

    int hitPoints();

    String playerName();

    Long campaignId();
}
