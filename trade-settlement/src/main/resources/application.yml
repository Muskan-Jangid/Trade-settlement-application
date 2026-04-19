spring:
  application:
    name: trade-settlement

  # ── H2 In-Memory Database ─────────────────────────────────────────────────
  datasource:
    url: jdbc:h2:mem:settlementdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: ""

  h2:
    console:
      enabled: true          # http://localhost:8080/h2-console  (dev only)
      path: /h2-console

  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop  # tables created on start, dropped on shutdown
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  # ── Seed data ─────────────────────────────────────────────────────────────
  sql:
    init:
      mode: always

# ── Actuator (liveness + readiness) ──────────────────────────────────────────
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always
      probes:
        enabled: true   # exposes /actuator/health/liveness & /readiness

server:
  port: 8080

logging:
  level:
    com.fintech: DEBUG
