# 🧩 Multi-Tenant Event Analytics Pipeline

## 🎯 Project Purpose
Build a multi-tenant event analytics pipeline where each tenant sends events via an SDK → your backend → Kafka → a consumer service → MongoDB for analytics.

## 🛠️ High-Level Architecture

### 1. SDK
- Captures events from client apps
- Sends them to the Ingestion API with `X-API-KEY` header

### 2. Spring Boot Ingestion API
- Validates tenant API key using **Spring Filters**
- Uses **BCrypt** to verify the hashed tenant key
- Publishes the validated event to Kafka topic `event_stream`

### 3. Kafka (`event_stream` Topic)
- Acts as a scalable buffer for event ingestion
- Ensures high-throughput event delivery

### 4. Kafka Consumer (Spring Boot Microservice)
- Consumes events from `event_stream`
- Performs transformation/enrichment if needed
- Writes events into MongoDB collections

### 5. MongoDB
- Stores tenant metadata
- Stores processed events for analytics dashboards

---

