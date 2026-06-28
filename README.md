# Canteen Ordering Mini Program

A full-stack canteen food ordering system with admin panel, WeChat mini-program client, and server backend.

## Quick Start

```bash
# Start with Docker
docker-compose up -d

# Or manually:
cd canteen-server && mvn spring-boot:run
cd canteen-admin && npm install && npm run dev
cd canteen-miniapp && npm install && npm run dev
```

## Structure

- `canteen-server/` - Spring Boot backend (Java)
- `canteen-miniapp/` - WeChat mini-program client
- `canteen-admin/` - Admin management panel
- `sql/` - Database initialization scripts
- `nginx/` - Reverse proxy configuration
