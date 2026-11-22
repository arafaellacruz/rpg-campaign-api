package br.edu.rpg;

import br.edu.rpg.controller.CampaignController;
import br.edu.rpg.controller.Controller;
import br.edu.rpg.controller.GameMasterController;
import br.edu.rpg.controller.GameSessionController;
import br.edu.rpg.controller.InventoryController;
import br.edu.rpg.controller.ItemController;
import br.edu.rpg.controller.ParticipationController;
import br.edu.rpg.controller.PlayerCharacterController;
import br.edu.rpg.db.DatabaseManager;
import br.edu.rpg.http.Router;
import br.edu.rpg.repository.CampaignRepository;
import br.edu.rpg.repository.CampaignRepositoryH2;
import br.edu.rpg.repository.GameMasterRepository;
import br.edu.rpg.repository.GameMasterRepositoryH2;
import br.edu.rpg.repository.GameSessionRepository;
import br.edu.rpg.repository.GameSessionRepositoryH2;
import br.edu.rpg.repository.InventoryRepository;
import br.edu.rpg.repository.InventoryRepositoryH2;
import br.edu.rpg.repository.ItemRepository;
import br.edu.rpg.repository.ItemRepositoryH2;
import br.edu.rpg.repository.PlayerCharacterRepository;
import br.edu.rpg.repository.PlayerCharacterRepositoryH2;
import br.edu.rpg.repository.SessionParticipationRepository;
import br.edu.rpg.repository.SessionParticipationRepositoryH2;
import br.edu.rpg.service.CampaignReportService;
import br.edu.rpg.service.CampaignReportServiceImpl;
import br.edu.rpg.service.CampaignService;
import br.edu.rpg.service.CampaignServiceImpl;
import br.edu.rpg.service.GameMasterService;
import br.edu.rpg.service.GameMasterServiceImpl;
import br.edu.rpg.service.GameSessionService;
import br.edu.rpg.service.GameSessionServiceImpl;
import br.edu.rpg.service.InventoryService;
import br.edu.rpg.service.InventoryServiceImpl;
import br.edu.rpg.service.ItemService;
import br.edu.rpg.service.ItemServiceImpl;
import br.edu.rpg.service.PlayerCharacterService;
import br.edu.rpg.service.PlayerCharacterServiceImpl;
import br.edu.rpg.service.SessionParticipationService;
import br.edu.rpg.service.SessionParticipationServiceImpl;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public final class Main {

    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_DB_URL = "jdbc:h2:file:./data/rpgdb;DB_CLOSE_DELAY=-1";

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        int port = resolvePort(args);
        String jdbcUrl = System.getenv().getOrDefault("RPG_DB_URL", DEFAULT_DB_URL);

        DatabaseManager database = new DatabaseManager(jdbcUrl, "sa", "");
        database.initializeSchema();

        GameMasterRepository gameMasters = new GameMasterRepositoryH2(database);
        CampaignRepository campaigns = new CampaignRepositoryH2(database);
        GameSessionRepository sessions = new GameSessionRepositoryH2(database);
        PlayerCharacterRepository characters = new PlayerCharacterRepositoryH2(database);
        ItemRepository items = new ItemRepositoryH2(database);
        SessionParticipationRepository participations = new SessionParticipationRepositoryH2(database);
        InventoryRepository inventory = new InventoryRepositoryH2(database);

        GameMasterService gameMasterService = new GameMasterServiceImpl(gameMasters);
        CampaignService campaignService = new CampaignServiceImpl(campaigns, gameMasters);
        GameSessionService sessionService = new GameSessionServiceImpl(sessions, campaigns, participations);
        PlayerCharacterService characterService = new PlayerCharacterServiceImpl(characters, campaigns, participations);
        ItemService itemService = new ItemServiceImpl(items);
        SessionParticipationService participationService =
                new SessionParticipationServiceImpl(participations, sessions, characters);
        InventoryService inventoryService = new InventoryServiceImpl(inventory, characters, items);
        CampaignReportService reportService =
                new CampaignReportServiceImpl(campaigns, sessions, characters, participations);

        List<Controller> controllers = List.of(
                new GameMasterController(gameMasterService, campaignService),
                new CampaignController(campaignService, reportService),
                new GameSessionController(sessionService),
                new PlayerCharacterController(characterService),
                new ItemController(itemService),
                new ParticipationController(participationService),
                new InventoryController(inventoryService));

        Router router = new Router();
        router.get("/health", context -> context.json(200, Map.of("status", "ok")));
        controllers.forEach(controller -> controller.registerRoutes(router));

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", router);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(1)));

        System.out.println("RPG Campaign API running on http://localhost:" + port);
        System.out.println("Database: " + jdbcUrl);
    }

    private static int resolvePort(String[] args) {
        String value = args.length > 0 ? args[0] : System.getenv("PORT");
        if (value == null || value.isBlank()) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port: " + value);
        }
    }
}
