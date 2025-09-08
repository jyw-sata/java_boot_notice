# 운영 환경 배포 가이드

## 1. 환경 변수 설정
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_HOST=your-database-host
export DB_USERNAME=your-db-username  
export DB_PASSWORD=your-db-password
export REDIS_HOST=your-redis-host
export JWT_SECRET=your-secure-jwt-secret-key
export LOG_LEVEL=INFO
```

## 2. 데이터베이스 설정
```sql
CREATE DATABASE notice_system_prod WITH ENCODING 'UTF8';
CREATE USER notice_user WITH PASSWORD 'secure_password';
GRANT ALL PRIVILEGES ON DATABASE notice_system_prod TO notice_user;
```

## 3. Docker Compose 운영 설정
```yaml
version: '3.8'
services:
  notice-app:
    image: notice-system:1.0.0
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_HOST: your-db-host
      DB_USERNAME: your-username
      DB_PASSWORD: your-password
      REDIS_HOST: your-redis-host
      JWT_SECRET: your-jwt-secret
    deploy:
      replicas: 2
      resources:
        limits:
          cpus: '0.5'
          memory: 1G
        reservations:
          cpus: '0.25'
          memory: 512M
```

## 4. 모니터링 설정
- Prometheus: http://localhost:8080/actuator/prometheus
- Health Check: http://localhost:8080/actuator/health
- Application Logs: /var/log/notice-system.log

## 5. 백업 전략
```bash
# 데이터베이스 백업
pg_dump -h $DB_HOST -U $DB_USERNAME notice_system_prod > backup_$(date +%Y%m%d).sql

# Redis 백업
redis-cli --rdb backup_redis_$(date +%Y%m%d).rdb
```
