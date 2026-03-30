# MindFlow — Entorno local

## Requisitos previos
- Docker Desktop 4.x corriendo
- Puerto 5432 libre (PostgreSQL)
- Puerto 6379 libre (Redis)

## Primer arranque

```bash
# 1. Clonar el repo y entrar al directorio
git clone https://github.com/tu-usuario/mindflow.git
cd mindflow

# 2. Crear tu archivo de entorno local
cp .env.example .env
# Editar .env si necesitas cambiar algún valor

# 3. Levantar los servicios
docker compose up -d

# 4. Verificar que todo está corriendo
docker compose ps
```

## Verificar servicios

```bash
# PostgreSQL — debe responder con la versión
docker exec -it mindflow-postgres psql -U mindflow_user -d mindflow_db -c "SELECT version();"

# Redis — debe responder PONG
docker exec -it mindflow-redis redis-cli ping
```

## Comandos del día a día

| Comando | Descripción |
|---------|-------------|
| `docker compose up -d` | Levanta todos los servicios |
| `docker compose down` | Para los servicios (datos persisten) |
| `docker compose down -v` | Para y borra todos los datos |
| `docker compose ps` | Estado de los servicios |
| `docker compose logs -f postgres` | Logs en tiempo real de Postgres |
| `docker compose logs -f redis` | Logs en tiempo real de Redis |

## Conexión desde DBeaver / TablePlus

| Campo | Valor |
|-------|-------|
| Host | localhost |
| Puerto | 5432 |
| Base de datos | mindflow_db |
| Usuario | mindflow_user |
| Contraseña | (ver .env) |

## Notas para S2 (Spring Boot)

Cuando Spring Boot corra **dentro de Docker**, las URLs de conexión
usan el nombre del servicio, no localhost:

```properties
# Spring Boot corriendo en Docker (S2)
spring.datasource.url=jdbc:postgresql://postgres:5432/mindflow_db
spring.data.redis.host=redis

# Spring Boot corriendo en IntelliJ (desarrollo local)
spring.datasource.url=jdbc:postgresql://localhost:5432/mindflow_db
spring.data.redis.host=localhost
```
