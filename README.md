# 🚀 Event-Driven Microservices with Kafka & Saga Pattern

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/SpringBoot-Microservices-green)
![Kafka](https://img.shields.io/badge/Apache-Kafka-black)
![Docker](https://img.shields.io/badge/Docker-Containerized-blue)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

A **production-style event-driven microservices architecture** built using **Spring Boot and Apache Kafka**.
This project demonstrates **distributed transaction management using the Saga Pattern**, service discovery, API gateway routing, observability, and containerized deployment.

---

# 🏗️ Architecture Overview

This system consists of multiple independent microservices communicating asynchronously using Kafka events.

### 🔁 Architecture Flow

Client → API Gateway → Order Service → Kafka → Inventory Service → Kafka → Payment Service → Kafka → Order Service

Key patterns implemented:

* Event-Driven Architecture
* Saga Pattern for Distributed Transactions
* Retry Topics & Dead Letter Queue
* API Gateway Pattern
* Service Discovery
* Observability with Prometheus & Grafana
* Containerized Deployment using Docker Compose

---

# 🖼️ Architecture Diagram

Add your architecture image in the project root.

![Architecture](Event-driven-architecture.png)

Then reference it like this:

![Architecture](event-driven-architecture.png)

---

# 🧰 Tech Stack

| Layer             | Technology           |
| ----------------- | -------------------- |
| Backend           | Java 17, Spring Boot |
| API Gateway       | Spring Cloud Gateway |
| Service Discovery | Eureka Server        |
| Messaging         | Apache Kafka         |
| Database          | MySQL                |
| Monitoring        | Prometheus           |
| Visualization     | Grafana              |
| Containerization  | Docker               |
| Orchestration     | Docker Compose       |

---

# 🧩 Microservices

## 📦 Order Service

Responsibilities:

* Create new orders
* Publish `order-created` event
* Listen to payment events
* Update order status

Events Produced

```
order-created
```

Events Consumed

```
payment-completed
payment-failed
```

---

## 📦 Inventory Service

Responsibilities:

* Validate product stock
* Reserve inventory
* Publish inventory result event

Events Consumed

```
order-created
```

Events Produced

```
inventory-reserved
inventory-failed
```

---

## 💳 Payment Service

Responsibilities:

* Process payment for reserved inventory
* Publish payment result event

Events Consumed

```
inventory-reserved
```

Events Produced

```
payment-completed
payment-failed
```

---

# 🔄 Event Flow (Saga Pattern)

Step-by-step flow:

1️⃣ Client sends request to API Gateway
2️⃣ Gateway routes request to Order Service
3️⃣ Order Service publishes `order-created` event
4️⃣ Inventory Service consumes event and checks stock
5️⃣ Inventory publishes `inventory-reserved` or `inventory-failed`
6️⃣ Payment Service processes payment if inventory reserved
7️⃣ Payment publishes `payment-completed` or `payment-failed`
8️⃣ Order Service updates order status accordingly

This implements a **Saga-based distributed transaction**.

---

# 🛡️ Fault Tolerance

To improve system reliability, the following mechanisms are implemented.

### 🔁 Retry Topics

If a message fails processing it is retried automatically.

### ☠️ Dead Letter Topic (DLT)

If retries are exhausted the message is moved to a **Dead Letter Topic**.

Benefits:

* Prevents message loss
* Improves system resiliency
* Enables debugging of failed events

---

# 📊 Observability

Application metrics are exposed using **Spring Boot Actuator**.

Metrics endpoint:

```
/actuator/prometheus
```

Metrics are scraped by **Prometheus** and visualized in **Grafana dashboards**.

Example metrics:

```
jvm_memory_used_bytes
http_server_requests_seconds_count
```

### Access Monitoring Tools

Prometheus

```
http://localhost:9090
```

Grafana

```
http://localhost:3000
```

Default Grafana login

```
username: admin
password: admin
```

---

# ▶️ Running the Project

## 🔧 Prerequisites

Install the following:

* Java 17
* Docker
* Docker Compose
* Maven

---

## 🏗️ Build Services

```
mvn clean package
```

---

## 🐳 Run with Docker

```
docker compose up --build
```

This will start:

* Eureka Server
* API Gateway
* Order Service
* Inventory Service
* Payment Service
* Kafka
* Zookeeper
* MySQL
* Prometheus
* Grafana

---

# 🌐 Service Ports

| Service           | Port |
| ----------------- | ---- |
| API Gateway       | 8080 |
| Order Service     | 8081 |
| Payment Service   | 8082 |
| Inventory Service | 8083 |
| Eureka Server     | 8761 |
| Prometheus        | 9090 |
| Grafana           | 3000 |

---

# 📡 Example API Request

Create Order

```
POST /orders
```

Example Request Body

```json
{
  "productId": "P100",
  "quantity": 2,
  "price": 2000
}
```

---

# 📁 Project Structure

```
event-driven-microservices
│
├── api-gateway
├── discovery-server
├── order-service
├── inventory-service
├── payment-service
│
├── docker
│   ├── prometheus
│   │   └── prometheus.yml
│   └── mysql
│       └── init.sql
│
├── docker-compose.yml
├── architecture-diagram.png
└── README.md
```

---

# 🎯 Key Learning Outcomes

This project demonstrates:

* Designing distributed systems
* Event-driven microservices architecture
* Kafka based asynchronous communication
* Saga pattern implementation
* Fault-tolerant messaging
* Observability and monitoring
* Containerized deployment

---

# 🔮 Future Improvements

Possible enhancements:

* Spring Cloud Config Server
* Distributed tracing with Zipkin
* Kubernetes deployment
* Circuit breaker using Resilience4j
* Authentication with OAuth2 / Keycloak

---

# 👨‍💻 Author

**Shridhar N**

GitHub:
Add your GitHub profile link here.

---

# 📜 License

This project is created for **learning and demonstration purposes**.
