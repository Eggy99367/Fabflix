# [Fabflix (Demo Page: http://fabflix.yhchen.com/login)](http://fabflix.yhchen.com/login)

A full-stack movie e-commerce application built for CS122B (Winter 2026). It pairs a React frontend with a Java Servlet backend to provide movie browsing, search, a shopping cart, checkout, and an admin dashboard. The app is containerized with Docker and deployed to Kubernetes, backed by a read/write-split MySQL primary–secondary setup and a Redis cache.

- **Team**: ig_piggy_bobby_chen
- **Members**: Vincent Chen, Pearl Chang
- **Project 5 Demo**: [Demo Video](https://drive.google.com/file/d/1djxKZEyGc9Mp-rv7up0QoaZLwkVzQzXv/view?usp=sharing)

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Frontend | React 19, React Router 7, Axios, jQuery UI (autocomplete), reCAPTCHA, CSS Modules |
| Backend | Java 11, Jakarta Servlet 6, Gson, Jasypt, Jedis (Redis client) |
| Database | MySQL 8 (primary/secondary replication with read/write split) |
| Cache / Sessions | Redis 7 |
| Build | Maven (WAR), Node/npm |
| Runtime | Tomcat 10 (JDK 11) |
| Deployment | Docker (multi-stage build), Kubernetes, NGINX Ingress |

### System Architecture

```
                        NGINX Ingress
                 /fabflix/api/login  │  /
                        │            │
                 ┌──────▼─────┐  ┌───▼────────┐
                 │  login     │  │  movies    │   (2 replicas each)
                 │  service   │  │  service   │
                 └──────┬─────┘  └───┬────────┘
                        │            │
         ┌──────────────┼────────────┼──────────────┐
         │              │            │              │
   ┌─────▼─────┐  ┌─────▼─────┐  ┌───▼──────┐
   │  Redis    │  │  MySQL    │  │  MySQL   │
   │ (session/ │  │ Primary   │  │Secondary │
   │  cache)   │  │ (write)   │  │ (read)   │
   └───────────┘  └───────────┘  └──────────┘
```

The backend can be deployed in two modes:
- **Monolithic**: a single `fabflix` service that serves every API ([fabflix.yaml](fabflix.yaml) + [ingress.yaml](ingress.yaml)).
- **Multi-service**: split into separate `login` and `movies` services, routed by path at the Ingress ([fabflix-multi.yaml](fabflix-multi.yaml) + [ingress-multi.yaml](ingress-multi.yaml)). A Maven profile (`login` / `movies` / `default`) selects which set of servlets is packaged.

---

## Features

- **Movie search & browsing**: multi-field search (title, year, director, star), sortable columns, pagination, and browsing by title initial or genre.
- **Live autocomplete**: title suggestions served from `/api/auto_complete` as you type (jQuery UI).
- **Single movie & star pages**: movie details, genres, cast, and ratings; star pages list all films the star appeared in.
- **Cart & checkout**: add/remove items, adjust quantities, validate a credit card at checkout, record the sale, and generate an order ID.
- **User login**: email/password auth with Google reCAPTCHA to block bots; sessions stored in Redis.
- **Admin dashboard** (`/_dashboard`): admin login, add a movie (via the `addMovie` stored procedure), add a star, and inspect the database schema and per-table row counts.
- **Performance optimizations**: Redis caching for hot queries, MySQL primary/secondary read/write split, horizontal scaling with multiple Kubernetes replicas, and session sticky affinity.

---

## Project Structure

```
.
├── src/
│   ├── common/          # Shared utilities: LoginFilter, RedisUtil, User, Admin, CartItem, Recaptcha
│   ├── login/           # LoginServlet (login service)
│   └── movies/          # Movie/cart/order/admin servlets (movies service)
├── frontend/            # React application
│   └── src/
│       ├── pages/       # home, login, MovieList, movie, star, cart, confirmation, admin pages
│       ├── components/  # MovieCard, TopNav, CartCard, PageNav, etc.
│       ├── layouts/     # MainLayout, DashboardLayout
│       ├── services/    # api.jsx (Axios instance), baseUrl.jsx
│       └── store/       # CartContext (cart state)
├── WebContent/          # WAR static assets and config
│   ├── WEB-INF/web.xml       # servlet config, JNDI resources, error page
│   └── META-INF/context.xml  # MySQL / Redis data sources
├── *.sql                # createtable, stored-procedure, load-data, movie-data
├── csv_package/         # Data CSVs for import
├── Dockerfile           # Multi-stage build (frontend → Maven WAR → Tomcat)
├── deploy_react.sh      # Build React and copy output into WebContent
├── pom.xml              # Maven config with login/movies/default profiles
├── *.yaml               # Kubernetes Deployment / Service / Ingress / Redis
├── img/  logs/          # Project 4 performance-test screenshots and logs
└── createtable.sql      # Database schema
```

---

## API Endpoints

| Method/Path | Service | Description |
| --- | --- | --- |
| `/api/login` | login | User login (reCAPTCHA-verified) |
| `/api/logout` | movies | Log out and clear the Redis session |
| `/api/movies` | movies | Movie search / listing (pagination, sorting, filtering) |
| `/api/movie` | movies | Single-movie details / add movie (admin) |
| `/api/star` | movies | Single star / add star (admin) |
| `/api/genres` | movies | Genre list |
| `/api/auto_complete` | movies | Search autocomplete suggestions |
| `/api/cart` | movies | Cart operations |
| `/api/order` | movies | Checkout / place order |
| `/api/admin_login` | movies | Admin login |
| `/api/schema` | movies | Database schema view (admin) |

`LoginFilter` intercepts every request: unauthenticated users are redirected to `/login`, and users without admin auth are redirected to `/_dashboard/login` when accessing `/_dashboard/*`.

---

## Database

The schema is defined in [createtable.sql](createtable.sql). Core tables: `movies`, `stars`, `stars_in_movies`, `genres`, `genres_in_movies`, `ratings`, `creditcards`, `customers`, `sales`, `employees`.

- [stored-procedure.sql](stored-procedure.sql): `addMovie` — inserts a movie and links its star and genre in a single transaction (auto-generating `tt` / `nm` IDs).
- [load-data.sql](load-data.sql) / [movie-data.sql](movie-data.sql) / [csv_package/](csv_package/): initial data import.

Connections are configured in [context.xml](WebContent/META-INF/context.xml): `jdbc/moviedb_master` (writes, pointing at `mysql-primary`) and `jdbc/moviedb_slave` (reads, pointing at `mysql-secondary`), with Redis at `redis-service:6379`.

---

## Local Development

**Prerequisites**: JDK 11, Maven, Node.js 18+, MySQL 8, Redis, Tomcat 10.

```bash
# 1. Create the database and import data
mysql -u root -p < createtable.sql
mysql -u root -p moviedb < load-data.sql          # or movie-data.sql
mysql -u root -p moviedb < stored-procedure.sql

# 2. Start the frontend dev server (proxies to https://localhost:8443)
cd frontend
npm install
npm start

# 3. Build the frontend and package the backend WAR
./deploy_react.sh                                  # output copied into WebContent/
mvn clean package -Pdefault                        # produces target/fabflix.war
```

> For local runs, change the data-source URLs in [context.xml](WebContent/META-INF/context.xml) to `localhost` (a commented example is kept in the file).

---

## Containerization & Deployment

### Docker

The [Dockerfile](Dockerfile) uses a multi-stage build: it first builds React with Node, produces the WAR with Maven, then copies it into a Tomcat 10 runtime. Use the `MVN_PROFILE` build arg to select a profile.

```bash
docker build --build-arg MVN_PROFILE=default -t <user>/cs122b-fabflix:v1 .
docker push <user>/cs122b-fabflix:v1
```

### Kubernetes

First create the secret needed to pull private images (`regcred`), then deploy:

```bash
# Monolithic deployment
kubectl apply -f redis.yaml
kubectl apply -f fabflix.yaml
kubectl apply -f ingress.yaml

# Or multi-service deployment (login + movies + redis)
kubectl apply -f fabflix-multi.yaml
kubectl apply -f ingress-multi.yaml
```

The Ingress maintains session affinity via a cookie (`stickounet`), ensuring a user's requests are routed to the same backend pod.
