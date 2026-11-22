package br.edu.rpg.service;

import br.edu.rpg.model.GameMaster;
import br.edu.rpg.repository.GameMasterRepository;

public class GameMasterServiceImpl extends AbstractCrudService<GameMaster> implements GameMasterService {

    public GameMasterServiceImpl(GameMasterRepository repository) {
        super(repository, "Game master");
    }
}
