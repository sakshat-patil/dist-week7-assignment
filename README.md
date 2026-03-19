# Microservice with Service Discovery (Spring Boot + Eureka)

## Architecture

```
┌─────────────────────────────────────────────────┐
│              Eureka Server (:8761)               │
│           (Service Registry / Dashboard)         │
└──────▲──────────────▲───────────────▲────────────┘
       │ register      │ register      │ discover
       │               │               │
┌──────┴──────┐ ┌──────┴──────┐ ┌──────┴──────┐
│  Service    │ │  Service    │ │   Client    │
│ Instance A  │ │ Instance B  │ │   (:8080)   │
│  (:8081)    │ │  (:8082)    │ │             │
└─────────────┘ └─────────────┘ └─────────────┘
```

**Flow:**
1. Eureka Server starts and waits for registrations
2. Two Service instances start and register themselves with Eureka
3. Client queries Eureka for available "greeting-service" instances
4. Client picks a random instance and forwards the request

## Prerequisites

- Java 17+
- Maven 3.8+

## Quick Start

### 1. Start the Eureka Server
```bash
cd eureka-server
mvn spring-boot:run
```
Open http://localhost:8761 to see the Eureka dashboard.

### 2. Start Service Instance A (port 8081)
```bash
cd service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081 --eureka.instance.instance-id=service-8081"
```

### 3. Start Service Instance B (port 8082)
```bash
cd service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082 --eureka.instance.instance-id=service-8082"
```

### 4. Start the Client
```bash
cd client
mvn spring-boot:run
```

### 5. Test it!
```bash
# Call the client endpoint multiple times — watch the instance ID change
curl http://localhost:8080/call-service
curl http://localhost:8080/call-service
curl http://localhost:8080/call-service
curl http://localhost:8080/call-service
```

You should see responses from both `:8081` and `:8082` in a random pattern.

## Project Structure

```
microservice-discovery/
├── eureka-server/       # Netflix Eureka registry
├── service/             # The microservice (run 2 copies)
├── client/              # Discovers + calls random instance
└── README.md
```

## Optional: Service Mesh (Istio / Linkerd)

In a service mesh setup, discovery is handled transparently:
- Each pod gets a **sidecar proxy** (Envoy for Istio, Linkerd-proxy for Linkerd)
- The mesh control plane manages service discovery, load balancing, mTLS, and observability
- Your application code doesn't change — the proxy intercepts traffic automatically

Benefits over explicit registry:
- **Traffic routing**: canary deployments, A/B testing, circuit breaking
- **Observability**: distributed tracing, metrics, access logs for free
- **Security**: mutual TLS between all services without code changes
