Version: 1.0 
Owner: Bishal Thakur 
Status: Draft → Ready for Development 
Tech: Java, Spring Boot, Kafka, PostgreSQL, Redis, Docker, Prometheus, Grafana 

1. Project Overview 

Modern platforms (CRM, e-commerce, fintech, SaaS) handle millions of events—user signups, payments, alerts, approvals, workflow triggers. 
These events must be processed reliably and asynchronously without blocking the main application. 

This project provides a scalable, event-driven backend engine that: 

Receives events from multiple services 
Pushes them to a message queue (Kafka) 
Executes workflows (email, audit logs, analytics updates, alerts) 
Tracks event history & state 
Provides monitoring via metrics & dashboards 

It mimics real production systems used by Salesforce, Stripe, and Uber, making it ideal for AMTS roles. 

2. Goals & Objectives 
✔ Primary Goals 

Build a scalable event ingestion API that accepts high-volume events. 
Implement a Kafka-based message routing system. 
Create workflow processors (notification, analytics, audit). 
Add retry logic + dead-letter queue (DLQ) for failed events. 
Store event history for tracking. 
Enable observability through metrics, logs, and dashboards. 
Deploy via Docker for easy local orchestration. 

✔ Non-Goals (for v1) 

No email/SMS integration (mock only). 
No UI/dashboard for workflow management. 
No multi-tenant support. 

3. Target Users 
1. Developers / Engineers 

Integrate their systems with a reliable event engine. 

2. System Architects 

Use this as a backend module for scalable microservice systems. 

3. Recruiters & Hiring Managers 

Evaluate your system-design + backend engineering capabilities. 

4. Core Features 
4.1 Event Ingestion API 

POST /api/v1/events 

Accepts event type, metadata, timestamp, payload. 
Validates schema. 
Stores event in DB as PENDING. 
Publishes event to Kafka topic. 

Example Input: 
{ 
  "eventType": "USER_SIGNUP", 
  "payload": { 
    "userId": "123", 
    "email": "abc@example.com" 
  } 
} 

4.2 Kafka Event Router 

events.main topic (all events flow through this) 

Partitions: 3 (to simulate parallelism) 

Producer publishes events 

Consumer groups: 

NotificationWorker 

AnalyticsWorker 

AuditWorker 

4.3 Workflow Processors 

Each event is consumed and processed by a separate micro-service (or module): 

1. Notification Worker 

Sends mock email/SMS notifications. 

Updates DB status → NOTIFIED. 

2. Analytics Worker 

Extracts key fields → stores analytics events. 

Updates status → ANALYZED. 

3. Audit Worker 

Logs event to audit table. 

Status → LOGGED. 

Workers run in parallel using Kafka consumer groups. 

4.4 Retry & Dead-Letter Queue 
Retry Rules: 

Retry 3 times 

Exponential backoff: 2s → 5s → 10s 

After 3 failures → move to events.dlq topic 

Kafka DLQ ensures message reliability. 

4.5 Event State Tracking 

PostgreSQL tables: 

events 

| id | event_type | payload | status | retries | created_at | 

audit_logs 

| id | event_id | message | created_at | 

analytics_events 

| id | event_id | extracted_data | created_at | 

Event status transitions: 

PENDING → PROCESSING → SUCCESS 
              ↓ 
        FAILED → RETRYING → DLQ 

4.6 Observability & Monitoring 

Using: 

Spring Boot Actuator 

Prometheus 

Grafana 

Metrics exposed: 

events_processed_total 

events_failed_total 

consumer_latency_ms 

retry_count 

queue_depth (via Kafka lag) 

Dashboard Panels: 

Processing rate 

Failure rate 

Consumer lag 

Worker latency 

5. Architecture 
High-Level Diagram 
        [ Event Producers / Clients ] 
                   | 
                   v 
        [ Spring Boot Ingestion API ] 
                   | 
          (Publish to Kafka) 
                   | 
           --------------------- 
           |        |         | 
           v        v         v 
[Notification] [Analytics] [Audit] 
   Worker         Worker     Worker 
           \        |        / 
            \       |       / 
             \      |      / 
              ----[Postgres]---- 
                      | 
                 [Prometheus] 
                      | 
                 [Grafana UI] 

6. Tech Stack 
Backend 

Java 17 

Spring Boot 3 

Spring Web 

Spring Data JPA 

Spring Actuator 

Messaging 

Apache Kafka 

Kafka Consumer Groups 

DLQ Topic 

Database 

PostgreSQL 

Redis (optional caching layer) 

Observability 

Prometheus 

Grafana 

Structured JSON logging 

DevOps 

Docker 

Docker Compose 

GitHub 

7. Non-Functional Requirements (NFRs) 
Performance 

Handle 5,000 events/min (local setup). 

Event ingestion latency < 50 ms. 

Scalability 

Horizontal scaling via: 

Kafka partitions 

Consumer groups 

Reliability 

At-least-once delivery guarantee. 

DLQ-enabled. 

Maintainability 

Modular package structure: 

controller 

service 

repository 

kafka 

workers 

config 

8. Success Metrics 
Metric 	 Target 
Event throughput 	 ≥ 5k/min 
Processing success rate 	 ≥ 99% 
End-to-end latency 	 < 200 ms 
Retry success 	 > 70% 
System crashes 	 0 