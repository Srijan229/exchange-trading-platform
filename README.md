# Exchange | Paper Trading Platform

A full-stack futures trading platform built to explore how an exchange accepts orders, matches buyers and sellers, manages collateral, and tracks positions. Trade BTC-PERP and ETH-PERP with virtual funds through a live dashboard backed by a Java matching engine and PostgreSQL.

### [Explore the live application →](https://exchange-paper-trading.onrender.com/)

The hosted workspace is shared and publicly accessible: visitors can place or cancel orders and update practice prices. Balances and prices are virtual, and no real funds or market connections are involved. The free service may take a moment to wake after inactivity.

![Trading workspace showing the order book, order entry, and account overview](docs/images/Screenshot%202026-11-21%20122118.png)

*An earlier dashboard view; the current interface includes updated labels, order guidance, and matching feedback.*

## Explore a trade

1. Open the [live dashboard](https://exchange-paper-trading.onrender.com/) and choose **BTC-PERP**.
2. Select **Buy / Long**, choose **alice**, and place an order for **1 contract** at a limit price of **$50**. If no compatible sell order exists, the order waits in the book.
3. Select **Sell / Short**, choose **maker**, and place an order for **1 contract** at **$50**. Compatible orders from different accounts can match.
4. Review **Trade history** and switch between the accounts to see the resulting long and short positions. Change the mark price to explore unrealized profit and loss.

The hosted market is shared, so existing orders, balances, and prices may affect the outcome. A buy limit matches a sell at the same price or lower; a sell limit matches a buy at the same price or higher. An account cannot match against itself.

## Features

| Area | What it does |
| --- | --- |
| Order matching | Processes limit orders using price-time priority and the resting order's price; supports partial fills and cancellation. |
| Markets | Offers BTC-PERP and ETH-PERP with independent market queues and a shared account balance. |
| Accounts and positions | Displays equity, available collateral, margin, open positions, and realized and unrealized profit and loss. |
| Risk controls | Reserves collateral for orders, checks margin, and creates reduce-only liquidation orders when maintenance requirements are breached. |
| Live workspace | Shows the order book, recent fills, open orders, events, guided instructions, and order status updates. |
| Local scenarios | Provides isolated walkthroughs for shared collateral and liquidation recovery, including recovery after a backend restart. |

The hosted version uses one shared exchange and does not include the isolated scenario workspace. The scenario controls are available when running locally with Docker Compose.

## Technology

| Layer | Tools |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring JDBC |
| Data | PostgreSQL, Flyway migrations |
| Frontend | React, TypeScript, Vite, Server-Sent Events |
| Testing | JUnit 5, PostgreSQL integration tests, GitHub Actions |
| Deployment | Docker, Render, Neon |

## How it works

```mermaid
flowchart LR
    UI[React dashboard] -->|REST requests| API[Spring Boot API]
    API -->|Live update hints| UI
    API --> BTC[BTC-PERP queue]
    API --> ETH[ETH-PERP queue]
    BTC --> DB[(PostgreSQL)]
    ETH --> DB
    API --> RISK[Risk and recovery]
    RISK --> DB
```

Each market has a bounded queue and a worker that processes commands in order. PostgreSQL account locks coordinate collateral across markets. A fill and its resulting order, position, balance, and event changes are committed together. The dashboard receives server-sent update notifications and refreshes its view from persisted data.

For more detail on concurrency, risk, recovery, and limitations, see [Exchange design and implementation](docs/engineering.md).

## Run locally

**Prerequisite:** Docker Desktop with Docker Compose.

```bash
git clone https://github.com/Srijan229/exchange-trading-platform.git
cd exchange-trading-platform
docker compose up --build
```

Open **http://localhost:3000** for the dashboard. The main API is available at `http://localhost:8080/api`. The first build downloads the required images and dependencies. PostgreSQL data persists in Docker volumes.

Stop the services with:

```bash
docker compose stop
```

The local scenario workspace uses a separate backend and database, so loading a scenario resets scenario data only. Choose **Scenarios** in the dashboard to explore liquidation recovery or shared collateral.

## Development and verification

For frontend development, start the Compose backends, then run:

```bash
cd frontend
npm ci
npm run dev
```

Run `npm run check` and `npm run build` from `frontend` to check and build the dashboard. The Maven wrapper runs the Java tests with `./mvnw test` on macOS/Linux or `mvnw.cmd test` on Windows. Integration tests use PostgreSQL and normally require Docker. If using `TEST_DATABASE_URL` instead, point it only at a **dedicated disposable database**: the tests reset its tables.

GitHub Actions checks the Java application against PostgreSQL and builds the frontend. See the [hosting notes](docs/render-hosting.md) for the Render and Neon configuration, and the [scenario recording guide](docs/demo-recording-guide.md) for local walkthroughs.

## Scope

This is a portfolio project designed for one active backend instance. It has no user authentication, real-market connectivity, or production-grade risk controls. In-memory queued commands are not replayed after a crash, and live notifications are refresh hints rather than a durable event stream. The hosted data is shared and may change as visitors use the app.
