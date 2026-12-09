# Architecture

Architecture: React client → Spring Boot API → PostgreSQL and durable job queue → isolated judge worker → verdict storage. Keep the execution service separate from the API. Redis and RabbitMQ may be added after the MVP.

Current integration: frontend and service foundations.
