# RPG Campaign API

REST API to manage tabletop RPG campaigns: game masters, campaigns, sessions, player characters
(Warrior, Mage and Rogue), items, inventories and session participation.

Built with **plain Java 21** and the JDK's own HTTP server. **No frameworks** (no Spring, Quarkus, Micronaut or
similar). Data is stored in an **embedded H2 database in file mode** (not in-memory), so it survives restarts.

## Table of contents

1. [Technologies](#technologies)
2. [Prerequisites](#prerequisites)
3. [Build and run](#build-and-run)
4. [Configuration](#configuration)
5. [Quick test](#quick-test)
6. [Domain model and relationships](#domain-model-and-relationships)
7. [API endpoints](#api-endpoints)
8. [Architecture](#architecture)
9. [Where each OO pillar appears](#where-each-oo-pillar-appears)
10. [Database](#database)
11. [Project structure](#project-structure)
12. [Troubleshooting](#troubleshooting)

## Technologies

| Technology | Why it is used |
|---|---|
| Java 21 (OpenJDK) | Language and runtime (records, sealed classes, pattern matching for switch, virtual threads) |
| `com.sun.net.httpserver.HttpServer` | HTTP server that ships with the JDK (no framework). A small `Router` was written on top of it |
| H2 2.x (embedded, file mode) | Relational database accessed through plain JDBC (`PreparedStatement`) |
| Jackson (`databind` + `jsr310`) | JSON <-> object conversion (allowed by the assignment) |
| Maven | Dependency management and build (`maven-shade-plugin` creates one executable JAR) |

## Prerequisites

* **JDK 21 or newer** (OpenJDK is fine). Check with `java -version`.
* **Maven 3.9+**. Check with `mvn -version`.
* `curl` (optional, only to try the API and run the smoke test).

## Build and run

### 1. Get the code

```bash
git clone <repository-url>
cd rpg-campaign-api
```

### 2. Compile and package

```bash
mvn clean package
```

This compiles the code and creates a single executable JAR with every dependency inside:
`target/rpg-campaign-api.jar`.

### 3. Run

```bash
java -jar target/rpg-campaign-api.jar
```

You should see:

```
RPG Campaign API running on http://localhost:8080
Database: jdbc:h2:file:./data/rpgdb;DB_CLOSE_DELAY=-1
```

On the first run the folder `data/` is created next to where you ran the command, and all tables are created
from `src/main/resources/schema.sql`. Stop the server with `Ctrl+C`.

### 4. Check that it works

```bash
curl http://localhost:8080/health
# {"status":"ok"}
```

### Running from IntelliJ IDEA

1. **File > Open** and select the project folder (IntelliJ imports the Maven project).
2. Make sure the project SDK is 21 (**File > Project Structure > Project**).
3. Open `br.edu.rpg.Main` and click the green arrow next to `main`.

## Configuration

Everything is optional.

| Setting | How | Default |
|---|---|---|
| HTTP port | first program argument or `PORT` environment variable | `8080` |
| Database URL | `RPG_DB_URL` environment variable | `jdbc:h2:file:./data/rpgdb;DB_CLOSE_DELAY=-1` |

Examples:

```bash
java -jar target/rpg-campaign-api.jar 9090
RPG_DB_URL="jdbc:h2:file:/tmp/rpg;DB_CLOSE_DELAY=-1" java -jar target/rpg-campaign-api.jar
```

The database user is `sa` with an empty password.

To start again from an empty database, stop the server and delete the `data/` folder.

## Quick test

With the server running, in another terminal:

```bash
bash smoke-test.sh                       # or: bash smoke-test.sh http://localhost:9090
```

The script calls every endpoint, including the error cases (400, 404, 405, 409), and prints
`Result: N passed, 0 failed`. It only needs `bash` and `curl`.

IntelliJ IDEA Ultimate users can also open `requests.http` and run the requests one by one.

### Example session with curl

```bash
# 1. a game master
curl -X POST localhost:8080/game-masters -H 'Content-Type: application/json' \
  -d '{"name":"Morgana","email":"morgana@example.com","yearsOfExperience":7}'

# 2. a campaign of that game master (use the id returned above)
curl -X POST localhost:8080/campaigns -H 'Content-Type: application/json' \
  -d '{"name":"Curse of the Crimson Throne","gameSystem":"D&D 5e","startDate":"2025-03-01","gameMasterId":1}'

# 3. a session inside the campaign
curl -X POST localhost:8080/campaigns/1/sessions -H 'Content-Type: application/json' \
  -d '{"number":1,"date":"2025-03-08","storySummary":"The party meets at the tavern","durationMinutes":180}'

# 4. a Mage (the "type" field chooses the subclass)
curl -X POST localhost:8080/characters -H 'Content-Type: application/json' \
  -d '{"type":"MAGE","name":"Elara","level":5,"hitPoints":25,"playerName":"Bruno","campaignId":1,"manaPoints":40,"magicSchool":"Evocation"}'

# 5. polymorphism: damage is calculated by each subclass
curl localhost:8080/characters/1/damage

# 6. the character plays the session and earns XP
curl -X POST localhost:8080/sessions/1/participations -H 'Content-Type: application/json' \
  -d '{"characterId":1,"xpEarned":150}'

# 7. campaign leaderboard
curl localhost:8080/campaigns/1/leaderboard
```

## Domain model and relationships

![Domain model](docs/class-diagram-model.png)

| Entity | Attributes |
|---|---|
| `GameMaster` | id, name, email, yearsOfExperience |
| `Campaign` | id, name, gameSystem, startDate, gameMasterId |
| `GameSession` | id, campaignId, number, date, storySummary, durationMinutes |
| `PlayerCharacter` (abstract) | id, name, level, hitPoints, playerName, campaignId |
| `Warrior` extends `PlayerCharacter` | strength, equippedWeapon |
| `Mage` extends `PlayerCharacter` | manaPoints, magicSchool |
| `Rogue` extends `PlayerCharacter` | stealthPoints |
| `Item` | id, name, type, rarity, goldValue |
| `SessionParticipation` (associative) | sessionId, characterId, xpEarned, attended |
| `InventoryEntry` (associative) | characterId, itemId, quantity, equipped |

**One-to-many (1..N)**

* `GameMaster` -> `Campaign`: a game master conducts many campaigns.
* `Campaign` -> `GameSession`: a campaign has many sessions.
* `Campaign` -> `PlayerCharacter`: a campaign has many characters.

**Many-to-many (N..N)**, each one through an associative entity that carries its own data

* `PlayerCharacter` <-> `GameSession` through `SessionParticipation` (`xpEarned`, `attended`).
* `PlayerCharacter` <-> `Item` through `InventoryEntry` (`quantity`, `equipped`).

> The original (Portuguese) entity names are: Mestre = `GameMaster`, Campanha = `Campaign`,
> Sessao = `GameSession`, Personagem = `PlayerCharacter`, Guerreiro = `Warrior`, Mago = `Mage`,
> Ladino = `Rogue`, ParticipacaoSessao = `SessionParticipation`, Inventario = `InventoryEntry`.

### Business rules

* Text fields cannot be blank, numbers have minimum values (for example `level >= 1`), emails must look like emails.
  These rules live inside the entities.
* A campaign needs an existing game master, and sessions and characters need an existing campaign.
* A character can only take part in sessions of **its own campaign**, and only once per session.
* A character or session that already has participations cannot be moved to another campaign (`409`).
* A character cannot receive the same item twice (change the quantity with `PUT` instead).
* Deleting a game master that still has campaigns is refused (`409`). Deleting a campaign also deletes its sessions,
  characters, participations and inventories (cascade). An item that is in some inventory cannot be deleted (`409`).

## API endpoints

All bodies and responses are JSON. `PUT` replaces the whole resource.

| Resource | Method and path | Success |
|---|---|---|
| Health | `GET /health` | 200 |
| Game masters | `GET /game-masters`, `POST /game-masters`, `GET/PUT/DELETE /game-masters/{id}` | 200 / 201 / 204 |
| | `GET /game-masters/{id}/campaigns` | 200 |
| Campaigns | `GET /campaigns`, `POST /campaigns`, `GET/PUT/DELETE /campaigns/{id}` | 200 / 201 / 204 |
| | `GET /campaigns/{id}/summary` | 200 |
| | `GET /campaigns/{id}/leaderboard` | 200 |
| Sessions | `GET /campaigns/{campaignId}/sessions`, `POST /campaigns/{campaignId}/sessions` | 200 / 201 |
| | `GET /sessions`, `POST /sessions`, `GET/PUT/DELETE /sessions/{id}` | 200 / 201 / 204 |
| Characters | `GET /characters`, `POST /characters`, `GET/PUT/DELETE /characters/{id}` | 200 / 201 / 204 |
| | `GET /campaigns/{campaignId}/characters` | 200 |
| | `GET /characters/{id}/damage` | 200 |
| Items | `GET /items`, `POST /items`, `GET/PUT/DELETE /items/{id}` | 200 / 201 / 204 |
| Participation (N..N) | `GET /sessions/{sessionId}/participations`, `POST /sessions/{sessionId}/participations` | 200 / 201 |
| | `PUT/DELETE /sessions/{sessionId}/participations/{characterId}` | 200 / 204 |
| | `GET /characters/{characterId}/participations` | 200 |
| Inventory (N..N) | `GET /characters/{characterId}/inventory`, `POST /characters/{characterId}/inventory` | 200 / 201 |
| | `PUT/DELETE /characters/{characterId}/inventory/{itemId}` | 200 / 204 |

**Error responses** always have the same shape:

```json
{"status": 404, "error": "Not Found", "message": "Campaign 99 not found"}
```

| Status | Meaning |
|---|---|
| 400 | Invalid data (blank field, bad JSON or date, unknown field, unknown character type, id that does not exist inside the body) |
| 404 | The resource in the URL does not exist, or there is no such route |
| 405 | The path exists but not for that HTTP method |
| 409 | Conflict: duplicate value, or the record is still referenced by other records |
| 500 | Unexpected error |

### Character JSON (polymorphic)

The `type` field (`WARRIOR`, `MAGE` or `ROGUE`) selects the subclass, in requests and in responses:

```json
{"type":"WARRIOR","name":"Thorin","level":3,"hitPoints":40,"playerName":"Ana","campaignId":1,"strength":10,"equippedWeapon":"Battle Axe"}
{"type":"MAGE","name":"Elara","level":5,"hitPoints":25,"playerName":"Bruno","campaignId":1,"manaPoints":40,"magicSchool":"Evocation"}
{"type":"ROGUE","name":"Shade","level":4,"hitPoints":30,"playerName":"Carla","campaignId":1,"stealthPoints":6}
```

Damage formulas (`GET /characters/{id}/damage`):

| Class | Formula |
|---|---|
| Warrior | `strength * 2 + level * 3 + 5` if a weapon is equipped (no `+ 5` otherwise) |
| Mage | `level * 4 + manaPoints / 2` |
| Rogue | `level * 3 + stealthPoints * 3` |

## Architecture

The application is split in layers. Each layer only talks to the one below it.

```
HTTP request
   |
   v
Router (br.edu.rpg.http)          matches method + path, builds a RequestContext, handles errors
   |
   v
Controller (br.edu.rpg.controller)    JSON <-> DTO, status codes. No business rules
   |
   v
Service (br.edu.rpg.service)          business rules and validations across entities
   |
   v
Repository (br.edu.rpg.repository)    SQL / JDBC. The only layer that knows about H2
   |
   v
DatabaseManager (br.edu.rpg.db)       connections and schema creation
```

![Architecture](docs/class-diagram-architecture.png)

`Main` wires everything by hand ("manual dependency injection"): it creates the database, the repositories, the
services that receive the repositories, and the controllers that receive the services.
Game masters and items have no extra rules, so they use `CrudService` directly, without a subclass.

## Where each OO pillar appears

| Pillar | Where | How |
|---|---|---|
| **Abstraction** | `PlayerCharacter`, `BaseEntity`, `CrudRepository`, `JdbcSupport` (abstract classes); `Controller` (interface) | `PlayerCharacter` is an abstract concept that cannot be instantiated. `CrudRepository` hides the SQL of the CRUD operations: each repository only says its table, columns and how to read a row |
| **Encapsulation** | All entities in `model` | Private fields, access through getters and setters that validate (`Validate` helper). It is impossible to build a `Warrior` with negative strength |
| **Inheritance** | `BaseEntity` -> `GameMaster`, `Campaign`, `GameSession`, `Item`, `PlayerCharacter`; `PlayerCharacter` -> `Warrior`, `Mage`, `Rogue`; `CrudService`, `CrudRepository`, `JdbcSupport`, `CrudController` | Shared behaviour is written once in the parent (id handling, CRUD flow, JDBC plumbing, REST routes) |
| **Polymorphism** | `PlayerCharacter.calculateDamage()`, `specialAbility()`; `Controller.registerRoutes()`; the `validateReferences()` hooks of each `CrudService` subclass | `GET /characters/{id}/damage` never asks which subclass it has: each one answers with its own formula. `Main` registers all controllers through the `Controller` type |

Other design ideas used: **Template Method** (`CrudRepository`, `CrudService`, `PlayerCharacter.describe()`),
**DTO + Mapper** (entities never travel as JSON), **single-table inheritance** (database),
**sealed classes with pattern matching** (the compiler checks that every `switch` handles all character types),
and **functional interfaces** (`RowMapper`, `StatementBinder`, `RouteHandler`).

Low coupling: the services receive repositories by constructor and know nothing about JDBC, and the repositories know
nothing about HTTP. Exceptions follow the same rule: `exception` has no HTTP code, and only `ErrorHandler` turns
exceptions into status codes.

## Database

H2 in **file mode**: the data lives in `data/rpgdb.mv.db`. The schema is in
[`src/main/resources/schema.sql`](src/main/resources/schema.sql) and is executed at start-up with
`CREATE TABLE IF NOT EXISTS`, so running it again never erases data.

| Table | Notes |
|---|---|
| `game_master` | `email` is unique |
| `campaign` | FK to `game_master` (`ON DELETE RESTRICT`) |
| `game_session` | FK to `campaign` (`ON DELETE CASCADE`), `(campaign_id, session_number)` is unique |
| `game_character` | **Single-table inheritance**: column `type` (`WARRIOR`, `MAGE`, `ROGUE`) says which subclass the row is. Subclass columns are nullable and a `CHECK` makes each type fill the ones it needs. FK to `campaign` (`CASCADE`) |
| `item` | |
| `session_participation` | N..N table, composite primary key `(session_id, character_id)`, both FKs `CASCADE` |
| `inventory_entry` | N..N table, composite primary key `(character_id, item_id)`, FK to character `CASCADE`, FK to item `RESTRICT` |

All SQL uses `PreparedStatement`, which prevents SQL injection. Integrity errors raised by the database are translated
into `409` (duplicates, records still in use) or `400` (violated checks).

To inspect the data with a tool, stop the application first: in file mode only one process can open the database at a
time. In IntelliJ IDEA Ultimate add an H2 data source in **Embedded** mode that points to `data/rpgdb` and use the user
`sa` with an empty password.

## Project structure

```
rpg-campaign-api
├── pom.xml
├── README.md
├── requests.http                 sample requests for IntelliJ IDEA Ultimate
├── smoke-test.sh                 end-to-end test with curl
├── docs/                         class diagrams
└── src/main
    ├── resources/schema.sql
    └── java/br/edu/rpg
        ├── Main.java             wiring + HTTP server start
        ├── model/                entities, enum, validation helper
        ├── repository/           SQL / JDBC access (H2)
        ├── service/              business rules
        ├── controller/           REST endpoints
        ├── http/                 Router, RequestContext, JSON, error handling
        ├── dto/                  JSON shapes of requests and responses
        ├── mapper/               entity <-> DTO conversion
        ├── exception/            application exceptions
        └── db/                   DatabaseManager (JDBC connections, schema creation)
```

## Troubleshooting

| Problem | Solution |
|---|---|
| `release version 21 not supported` | Maven is running on an older JDK. Install JDK 21+ and check `mvn -version` (it prints the Java version in use) |
| `Address already in use` | Port 8080 is busy. Use another one: `java -jar target/rpg-campaign-api.jar 9090` |
| `Database may be already in use` | Another process (the application or a database tool) has `data/rpgdb` open. Close it and try again |
| `Wrong user name or password` | A database created by someone else with different credentials. Stop the server, delete the `data/` folder and start again |
| Everything is empty after a restart | You started the JAR from a different folder: `data/` is created in the folder where the command runs |
