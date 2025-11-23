# Design and Implementation Document: Adaptive RAG Knowledge Base Architecture

## 1. Overview

This project is a Proof of Concept (POC) for an **Adaptive RAG (Retrieval-Augmented Generation) Knowledge Base Architecture**. It addresses the challenge of managing a large number of knowledge bases (KBs) with varying sizes in a multi-tenant environment.

The core philosophy is **"Start Shared, Scale Dedicated"**:
- **Small KBs** share a single Elasticsearch index (using routing) to minimize resource overhead.
- **Large KBs** are automatically promoted to their own dedicated indices when they exceed a defined document threshold (e.g., 100k documents).

This approach balances cost-efficiency for the long tail of small tenants with performance isolation for large enterprise tenants.

## 2. Architecture

### 2.1 High-Level Components

*   **Spring Boot Application**: The core control plane handling ingestion, search, and lifecycle management.
*   **MySQL**: Stores the "Source of Truth" metadata for Knowledge Bases (ID, current index policy, document count, status).
*   **Elasticsearch**: The vector database storing the actual content and embeddings.
    *   **Shared Index**: Uses custom routing (`routing=kb_id`) to co-locate data for a single tenant on the same shard.
    *   **Dedicated Indices**: Created on-demand for large tenants.
    *   **ILM (Index Lifecycle Management)**: Manages rollover and retention for the shared index.

### 2.2 Data Flow

1.  **Ingestion Request**: Client sends a document for `kb_id`.
2.  **Metadata Lookup**: App checks MySQL for the current `physical_index` and `status` of the KB.
3.  **Routing**:
    *   If `SHARED`: Writes to the shared write alias (e.g., `shared_kb_write_alias`) with `routing=kb_id`.
    *   If `DEDICATED`: Writes directly to the dedicated index (e.g., `kb_tenant_123`).
4.  **Threshold Check**: After ingestion, the app increments the doc count in MySQL.
    *   If `count > threshold` AND policy is `SHARED`, a **Migration Event** is triggered.

## 3. Data Model

### 3.1 MySQL Entities (`KbMetadata`)

Tracks the state of each Knowledge Base.

| Field | Type | Description |
| :--- | :--- | :--- |
| `kbId` | String (PK) | Unique identifier for the Knowledge Base. |
| `indexPolicy` | Enum | `SHARED` or `DEDICATED`. |
| `physicalIndex` | String | The actual ES index or alias to write to. |
| `docCount` | Long | Approximate count of documents to trigger migration. |
| `status` | Enum | `ACTIVE`, `MIGRATING`, `ARCHIVED`. |

### 3.2 Elasticsearch Document (`EsDocument`)

The actual data stored in Elasticsearch.

```json
{
  "kb_id": "tenant_123",       // Keyword, used for filtering
  "content": "...",            // Text, analyzed for full-text search
  "vector": [0.1, 0.5, ...],   // Dense Vector, for semantic search
  "_routing": "tenant_123"     // Metadata field, ensures shard locality
}
```

## 4. Key Workflows

### 4.1 Initialization (`EsIndexSetupService`)
On startup, the application ensures the Elasticsearch environment is ready:
1.  **ILM Policy**: Creates a policy (e.g., `kb_shared_policy`) defining rollover rules (e.g., 30GB or 20M docs).
2.  **Component Template**: Defines mappings (vectors, routing required) and settings.
3.  **Index Template**: Applies the component template to indices matching `kb_shared_*`.
4.  **Bootstrap Index**: Creates the initial index `kb_shared_000001` and aliases it to `shared_kb_write_alias`.

### 4.2 Ingestion (`KbIngestionService`)
*   **Transactional**: Metadata updates are transactional.
*   **Routing Enforcement**: Mandatory routing is used to ensure efficient search and future migration.
*   **Migration Trigger**: Checks `migrationThreshold` (default 100k) after every write.

### 4.3 Migration (Shared -> Dedicated)
*   **Trigger**: `KbIngestionService` detects threshold breach.
*   **Process** (handled by `KbMigrationService`):
    1.  Set status to `MIGRATING` (blocks writes to ensure consistency).
    2.  Create a new dedicated index (e.g., `kb_dedicated_<kb_id>`).
    3.  **Reindex**: Use Elasticsearch `_reindex` API with a query filter `term: { kb_id: <id> }` to move data from the shared index to the new dedicated index.
    4.  **Verify**: Check doc counts match.
    5.  **Delete Old Data**: Use `delete_by_query` on the shared index (optional/async to save space).
    6.  **Update Metadata**: Set policy to `DEDICATED`, update `physicalIndex`, set status to `ACTIVE`.

### 4.4 Search
*   **Routing**: Search requests MUST include the `routing` parameter. This limits the search to the specific shard holding the tenant's data, significantly improving performance on the shared index.

## 5. Configuration

Key properties in `application.properties`:

```properties
# Elasticsearch
app.elasticsearch.policy-name=kb_shared_policy
app.elasticsearch.index-pattern=kb_shared_*
app.elasticsearch.write-alias=shared_kb_write_alias
app.elasticsearch.vector-dims=384

# Migration
rag.migration.threshold=100000
```

## 6. Future Improvements

1.  **Async Migration**: Decouple migration from the ingestion thread using Spring Events or a message queue (Kafka/RabbitMQ).
2.  **Zero-Downtime Migration**: Implement a "double-write" or "read-from-both" strategy during reindexing to allow continuous availability.
3.  **Tiered Storage**: Move older dedicated indices to colder storage nodes (ILM for dedicated indices).
4.  **Vector Quantization**: Use byte-quantized vectors for massive scale.
