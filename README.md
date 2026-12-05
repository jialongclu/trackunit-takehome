# Shopping Cart API

A small Spring Boot REST service that lists, adds and removes items in a shopping cart, saves each cart to disk, and publishes an `ItemAdded` or `ItemRemoved` event for every change so other services (payments, analytics) can react.

## Setup

### Requirements

- **JDK 21.** Any distribution works (Temurin, Homebrew `openjdk@21`, etc.).
- **Nothing else.** Maven is not required; the project ships with the Maven wrapper (`./mvnw`), which downloads the right Maven version on first run.

Check your Java version:

```bash
java -version   # should report 21
```

If `java` is missing or older than 21 on macOS:

```bash
brew install openjdk@21
export JAVA_HOME=/opt/homebrew/opt/openjdk@21   # add to ~/.zshrc to keep it
```

### Run the tests

```bash
./mvnw test
```

The first run downloads dependencies and takes a minute or two; after that the 66 tests run in a few seconds.

### Start the service

```bash
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080`. Carts are saved as JSON files under `./data/carts/` (git-ignored), so they survive a restart. To start from an empty state, stop the app and run `rm -rf data/`.

Settings can be overridden at startup:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=9090 --cart.storage.dir=/tmp/carts"
```

Or build and run the jar:

```bash
./mvnw package
java -jar target/shopping-cart-0.0.1-SNAPSHOT.jar
```

## Using the API

The cart ID is a UUID chosen by the client; a cart is created the first time an item is added to it. Prices are never sent by the client: names and prices come from a built-in catalogue.

| Product ID | Name          | Unit price |
| ---------- | ------------- | ---------- |
| `sku-42`   | Tracker       | 19.99      |
| `sku-7`    | GPS Antenna   | 4.50       |
| `sku-100`  | Fleet Gateway | 149.00     |

| Method | Path                                | Body                          | Success                                                               |
| ------ | ----------------------------------- | ----------------------------- | --------------------------------------------------------------------- |
| GET    | `/carts/{cartId}/items`             | none                          | 200 with items, prices, line totals and cart total (empty if unknown) |
| POST   | `/carts/{cartId}/items`             | `{ "productId", "quantity" }` | 201 for a new line, 200 when merged into an existing line             |
| DELETE | `/carts/{cartId}/items/{productId}` | none; optional `?quantity=n`  | 204; without `quantity` the whole line is removed                     |

Errors are returned as RFC 9457 problem details (`application/problem+json`):

- **400:** a cart ID that isn't a UUID, a missing field, a quantity that isn't a positive integer, or an attempt to remove more than the cart holds (nothing changes in that case).
- **404:** a product that isn't in the catalogue (POST), or an unknown cart or a product that isn't in the cart (DELETE).

### Example session

```bash
C=5b1e7c2a-9d4f-4a8e-b2c1-7f3e9a0d6c41
U=http://localhost:8080/carts/$C/items

curl -i -H 'Content-Type: application/json' -d '{"productId":"sku-42","quantity":2}' $U   # 201
curl -i -H 'Content-Type: application/json' -d '{"productId":"sku-42","quantity":1}' $U   # 200, quantity now 3
curl -s $U
# {"items":[{"productId":"sku-42","name":"Tracker","quantity":3,"unitPrice":19.99,"lineTotal":59.97}],"total":59.97}

curl -s -X DELETE "$U/sku-42?quantity=5"
# {"title":"Bad Request","status":400,"detail":"Cannot remove 5 of sku-42; cart holds 3",...}

curl -i -X DELETE "$U/sku-42?quantity=1"   # 204, quantity now 2
curl -i -X DELETE "$U/sku-42"              # 204, line removed
```

Each successful POST or DELETE logs one event from the example payments and analytics consumers in the application output. Failed requests publish nothing.

## Design

A request flows controller → service → repository. The service loads the cart, applies the change, saves it, and only then publishes the event, so consumers never hear about a change that wasn't stored.

| Package            | Contents                                                                                |
| ------------------ | --------------------------------------------------------------------------------------- |
| `cart.api`         | `CartController`, request validation, error-to-problem mapping                          |
| `cart.domain`      | `Cart`, `CartItem`, and the sealed `CartEvent` with `ItemAdded` / `ItemRemoved` records |
| `cart.service`     | `CartService` and `CartView` (prices a cart from the catalogue)                         |
| `cart.persistence` | `CartRepository` with a JSON-file implementation and an in-memory one for tests         |
| `cart.events`      | `EventPublisher`, an in-memory fan-out publisher, and payments/analytics listeners      |
| `cart.catalog`     | Read-only `ProductCatalog` with a hard-coded implementation                             |

Key choices:

- **The catalogue is the single source of price.** A cart stores only product IDs and quantities, so a price change reaches every cart at once. Events carry the price at that moment, because they record what happened.
- **Money is `BigDecimal`**, 2 decimal places, rounded `HALF_UP`. Never `double`.
- **JSON file per cart** behind `CartRepository`. Each save writes a temp file and atomically moves it into place, so a crash never leaves a half-written cart. A database can replace it without touching cart logic.
- **Own `EventPublisher` interface** rather than Spring's application events, so the place where Kafka or an outbox relay plugs in is explicit. A failing listener is logged and does not fail the request or stop other listeners.

## How I used AI tools

I built this with **Claude Code** (Anthropic's coding agent, running Claude Opus) in my terminal. I wrote the design document and the build instructions; the agent did most of the typing, under rules I set: write each endpoint's tests first, watch them fail, implement until the whole suite passes, and commit each endpoint separately. I reviewed every step and stepped in where I disagreed.

### Changed

- **Concurrency.** The agent's first version of `CartService` held a per-cart lock around load, change, save and publish. I removed it: a lock in one JVM does nothing once there is more than one instance, and the real fix belongs in the database. I'd rather state the gap honestly than ship code that looks safe but isn't.
- **Test data.** Early tests leaned on the production catalogue's seed data. I introduced `TestCatalog` so each test declares the products it asserts on, and the agent followed that pattern for the remaining tests.
