package br.edu.rpg.controller;

import br.edu.rpg.dto.ItemDto;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.Item;
import br.edu.rpg.service.CrudService;

public class ItemController extends CrudController<Item, ItemDto> {

    public ItemController(CrudService<Item> service) {
        super(service, "/items", ItemDto.class);
    }

    @Override
    protected ItemDto toDto(Item entity) {
        return DtoMapper.toDto(entity);
    }

    @Override
    protected Item toModel(ItemDto dto) {
        return DtoMapper.toModel(dto);
    }
}
