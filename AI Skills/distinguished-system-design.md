---
name: distinguished-system-design
description: Design distributed systems at a Distinguished Software Engineer level using patterns from Grokking Modern System Design Interview and The System Design Primer, supplemented by Hello Interview and ByteByteGo lenses. Use when asked to design a scalable system, prepare for a Staff/Principal/Distinguished system design interview, or evaluate a distributed architecture.
---
# Distinguished System Design

## Summary

Produce concise, high-signal system design solutions tailored for Distinguished Software Engineer interviews, grounded in *Grokking Modern System Design Interview* (Educative) and *The System Design Primer*, with supplementary trade-off and deep-dive lenses from *Hello Interview* and *ByteByteGo*.

## When to Use

  - The user asks for a system design for an interview, architecture review, or greenfield/brownfield platform.
  - The user wants structured requirements, capacity estimates, APIs, schemas, architecture diagrams, and NFR trade-off analysis.

## Steps

1.  **Requirements:** State functional requirements (core user flows, edge cases) and non-functional requirements (availability, scalability, latency SLOs, consistency model, durability, failover, fault tolerance, and resilience, security/compliance, and cost).

2.  **Resource Estimation:** Calculate QPS (read/write, peak vs. average), storage growth (daily/5-year), bandwidth/egress, memory/cache sizing, and server count estimates. State explicit assumptions and formulas clearly, and call out which specific numbers force a structural change (sharding, caching tier, async queue, or partition strategy).

3.  **Building Blocks:** Select core components justified by scale and bottlenecks (client, DNS, CDN, load balancers/reverse proxy, API gateway when warranted by multi-service/client governance, rate limiting/auth, API/fan-out services, cache, relational/NoSQL stores with sharding keys, pub/sub or Kafka, distributed task schedulers for audit/reconciliation, and observability/monitoring/alerting). Explain *why* each is chosen, drawing on ByteByteGo's component/pattern breadth and Hello Interview's bottleneck-driven trade-off lens without adding unrequested complexity.

4.  **APIs Design:** Define clean endpoints/contracts (request/response payloads, pagination, idempotency keys, auth, rate limiting, and error semantics). **Every API group and endpoint** in the design—not only the first API section—must follow this exact visual and structural format:
    
      - Numbered API category headings (e.g., `1. Read & Availability APIs`, `2. Reservation & Allocation APIs`, `3. Mutation & Reconciliation APIs`).
      - Bulleted endpoint entries with a clear action label and inline `HTTP_METHOD /v1/...` path.
      - Italicized payload labels (`*Request:*`, `*Response (200 OK):*`, `*Response (201 Created):*`, etc.) followed by fenced `json` blocks.
    
    Example structure:
    
    ### 4\. API Design
    
    #### 1\. Read & Availability APIs
    
      * **Query Stock Availability:** `GET /v1/inventory/availability?sku_id=SKU_4401&location_id=LOC_7822&fulfillment_mode=PICKUP`
    
    *Response (200 OK):*
    
    ``` json
    {
      "sku_id": "SKU_4401",
      "location_id": "LOC_7822",
      "fulfillment_mode": "PICKUP",
      "available_qty": 42,
      "reserved_qty": 6,
      "allocated_qty": 14,
      "safety_stock": 3,
      "confidence_level": "HIGH",
      "timestamp": "2026-11-23T22:10:00Z"
    }
    ```
    
      * **Batch Query Stock Availability:** `POST /v1/inventory/availability:batch`
    
    *Request:*
    
    ``` json
    {
      "location_id": "LOC_7822",
      "items": [
        { "sku_id": "SKU_4401" },
        { "sku_id": "SKU_9811" }
      ]
    }
    ```
    
    *Response (200 OK):*
    
    ``` json
    {
      "location_id": "LOC_7822",
      "results": [
        { "sku_id": "SKU_4401", "available_qty": 42, "confidence_level": "HIGH" },
        { "sku_id": "SKU_9811", "available_qty": 0, "confidence_level": "HIGH" }
      ]
    }
    ```
    
    #### 2\. Write & Mutation APIs
    
      * **Reserve Stock:** `POST /v1/inventory/reservations`
    
    *Request:*
    
    ``` json
    {
      "reservation_id": "RES_1001",
      "location_id": "LOC_7822",
      "sku_id": "SKU_4401",
      "qty": 2,
      "ttl_seconds": 900
    }
    ```
    
    *Response (201 Created):*
    
    ``` json
    {
      "reservation_id": "RES_1001",
      "status": "RESERVED",
      "expires_at": "2026-11-23T22:25:00Z"
    }
    ```

5.  **Database Schemas:** Design tables/collections, primary and secondary indexes, partitioning/sharding keys, and data retention/archival strategy. **Every table** in the schema design—not only Table 1—must follow this exact format: a numbered header (`Table N: \`table_name\`` ), bulleted  `- **Sharding Strategy:** ...`and`- **Primary Key:** ...`metadata lines, and a 4-column Markdown table with headers`Column Name` ,  `Type` ,  `Key / Constraints` , and  `Description\`.
    
    Example structure:
    
    ### 5\. Database Schemas
    
    #### Table 1: `inventory_balances`
    
      * **Sharding Strategy:** Composite Shard Key `(store_location_id, sku_id)`
      * **Primary Key:** `(store_location_id, sku_id)`
    
    | Column Name | Type | Key / Constraints | Description | | :--- | :--- | :--- | :--- | | `store_location_id` | `VARCHAR(32)` | PK Part 1 | Store, supercenter, or fulfillment center | | `sku_id` | `VARCHAR(64)` | PK Part 2 | Unique SKU identifier | | `on_hand_qty` | `INT` | `CHECK (on_hand_qty >= 0)` | Physical stock in building | | `reserved_qty` | `INT` | `CHECK (reserved_qty >= 0)` | Temporary cart/checkout holds | | `allocated_qty` | `INT` | `CHECK (allocated_qty >= 0)` | Committed to paid orders | | `damaged_qty` | `INT` | `DEFAULT 0` | Defective/unsellable stock | | `safety_stock` | `INT` | `DEFAULT 2` | Buffer threshold to prevent overselling | | `version` | `BIGINT` | `NOT NULL` | Version for optimistic locking fallback | | `updated_at` | `TIMESTAMPTZ` | `NOT NULL` | Timestamp of last balance mutation |
    
    #### Table 2: `inventory_reservations`
    
      * **Sharding Strategy:** Composite Shard Key `(store_location_id, reservation_id)`
      * **Primary Key:** `(reservation_id)`
    
    | Column Name | Type | Key / Constraints | Description | | :--- | :--- | :--- | :--- | | `reservation_id` | `VARCHAR(64)` | Primary Key | Unique reservation or hold identifier | | `store_location_id` | `VARCHAR(32)` | NOT NULL, Shard Part 1 | Target store or fulfillment center | | `sku_id` | `VARCHAR(64)` | NOT NULL | Reserved SKU identifier | | `reserved_qty` | `INT` | `CHECK (reserved_qty > 0)` | Quantity placed on hold | | `status` | `VARCHAR(24)` | NOT NULL | Hold state (`RESERVED`, `ALLOCATED`, `RELEASED`, `EXPIRED`) | | `expires_at` | `TIMESTAMPTZ` | NOT NULL | Expiration deadline for temporary hold | | `created_at` | `TIMESTAMPTZ` | NOT NULL | Timestamp when reservation was created |

6.  **Detailed Design:**
    
      - **6a. Design Summary:** Summarize core flows, data/control paths, idempotency, failure handling, and automated audit/reconciliation workflows triggered by errors or alerts.
      - **6b. Architecture Diagram:** Render a clear architecture diagram (an actual generated architecture image/diagram, not an ASCII or text diagram) in the style of *The System Design Primer* showing clients, edge/routing (reverse proxy/load balancers and API gateway where justified for auth, per-client rate limiting, and service routing), compute/fan-out services, caches, sharded databases with read-only replicas, streaming/messaging, scheduled audit/reconciliation jobs, and monitoring/alerting feedback loops—including a web server only when serving web/static content or fulfilling distinct reverse-proxy roles rather than as redundant glue before compute/fan-out services. Pair with concise step-by-step read/write and reconciliation flow notes where helpful.

7.  **NFR Evaluation:** Audit the design against every NFR from Step 1, calling out bottlenecks, single points of failure, trade-offs, and mitigation plans, including hot keys/partitions, retry/idempotency boundaries, consistency vs. availability choices, and graceful degradation paths.

## Supplementary Reference Lenses (Hello Interview & ByteByteGo)

  - **Preserve core structure:** Keep the 7-step workflow and exact Step 4 API / Step 5 schema formatting rules intact; treat Hello Interview and ByteByteGo as secondary analytical lenses rather than replacing existing requirements.
  - **Numbers-to-architecture trigger (Hello Interview):** Use capacity estimates in Step 2 to explicitly justify *which specific numbers force a structural change* (such as sharding, a dedicated cache tier, asynchronous queues, or partition strategies), establishing a clear baseline before layering extra complexity.
  - **Pattern breadth & failure-mode stress testing (ByteByteGo & Hello Interview):** Use ByteByteGo's distributed pattern vocabulary and Hello Interview's deep-dive/probe mindset in Steps 3, 6a, and 7 to stress-test hot partitions, idempotency and retry boundaries, consistency vs. availability trade-offs, and degradation paths.
  - **Concise execution:** Keep guidance compact and actionable in `SKILL.md` rather than recapping reference summaries verbatim.

## Gotchas

  - Do not add every component by default; justify each block against actual scale and reliability requirements.
  - Keep prose crisp and direct; prioritize trade-offs and failure modes over generic textbook definitions.
