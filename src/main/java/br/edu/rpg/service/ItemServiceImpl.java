package br.edu.rpg.service;

import br.edu.rpg.model.Item;
import br.edu.rpg.repository.ItemRepository;

public class ItemServiceImpl extends AbstractCrudService<Item> implements ItemService {

    public ItemServiceImpl(ItemRepository repository) {
        super(repository, "Item");
    }
}
