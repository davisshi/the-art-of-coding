Here are structured study notes for [Istio & Service Mesh - simply explained in 15 mins](http://www.youtube.com/watch?v=16fgzklcF7Y) by TechWorld with Nana.

### 1. What Is a Service Mesh?

* A dedicated network layer that manages **service-to-service communication** in a microservices application.
* **Istio** is one popular implementation of the service mesh pattern.

### 2. Challenges of Microservices (Without a Service Mesh)

In a Kubernetes-based online shop (web server, payment, shopping cart, product inventory, database), developers otherwise have to build networking logic directly into each service:

* **Service endpoints & discovery:** Configuring and updating endpoints for every service another service calls.
* **In-cluster security:** Firewalls/proxies protect the cluster *perimeter*, but internal service-to-service traffic is unencrypted (plain HTTP) and unrestricted by default.
* **Resilience / retry logic:** Handling unreachable services or dropped connections inside application code.
* **Metrics & tracing:** Embedding client libraries (e.g., Prometheus for metrics, Zipkin for tracing) in every service to monitor HTTP errors, latency, and bottlenecks.
* **Result:** Developers spend time on networking/infrastructure boilerplate instead of business logic, making services heavier and more complex.

### 3. The Solution: Sidecar Pattern

* Extract all non-business networking logic (security, retries, metrics, routing) into a small **sidecar proxy** running alongside each microservice container in the same pod.
* You **do not** modify your application deployment YAML to add the proxy—the service mesh control plane automatically injects it into every pod.
* **Service Mesh = Control Plane + Data Plane (proxies).**

### 4. Traffic Splitting (Canary Deployments)

* Allows routing a small percentage of production traffic to a new version (e.g., **90%** to `payment-service v2.0`, **10%** to `v3.0`) to catch bugs safely before a full rollout.

### 5. Istio Architecture

* **Data Plane:** **Envoy** sidecar proxies (an independent open-source proxy project) injected into each microservice pod.
* **Control Plane:** **`istiod`** (single component).
* *Version note:* Prior to Istio 1.5, the control plane was split into separate components (**Citadel**, **Mixer**, **Galley**, etc.); since 1.5, they are consolidated into `istiod`.



### 6. Configuring Istio (CRDs)

* Managed with standard Kubernetes YAML files using **Custom Resource Definitions (CRDs)** applied via `kubectl`—keeping application YAML and mesh config cleanly separated.
* **Two core traffic CRDs:**
* **`VirtualService`:** Defines *how to route traffic* to a service (traffic splits, which services talk to which, retries, timeouts).
* **`DestinationRule`:** Defines *policies applied after routing* picks a destination (e.g., load-balancing strategy across pods).


* **Propagation flow:** You configure `istiod` via CRDs → `istiod` converts them to Envoy configs and pushes them to all Envoy proxies → proxies communicate directly with each other using those rules **without** going back to `istiod` on every request.

### 7. Built-In `istiod` Features

* **Dynamic service discovery:** Automatically registers new services/endpoints in a central registry so Envoy proxies can query them.
* **Security (CA & mTLS):** Acts as a Certificate Authority to issue certificates for encrypted, mutual TLS (mTLS) communication between sidecar proxies.
* **Metrics & tracing:** Collects telemetry from Envoy proxies for tools like Prometheus and tracing backends.

### 8. Istio Ingress Gateway

* Entry point into the Kubernetes cluster (alternative to an NGINX ingress controller).
* Runs as a pod acting as a load balancer, accepts external traffic, and routes it to internal microservices using a **`VirtualService`**.
* Configured with the **`Gateway` CRD**.

### 9. End-to-End Request Flow

1. **External user → Gateway:** Request enters the cluster at the Istio Ingress Gateway.
2. **Gateway → `web-server` pod:** Gateway evaluates `VirtualService` rules and forwards the request to `web-server`'s Envoy proxy, which forwards it over `localhost` to the `web-server` container.
3. **`web-server` → `payment-service`:** The `web-server` container sends the outbound call to its own Envoy proxy, which applies `VirtualService` + `DestinationRule` configs and communicates with `payment-service`'s Envoy proxy over **mTLS**.
4. **Telemetry:** Along the way, proxies collect metrics and tracing data and report them back to the control plane.