# RAG 知识库自适应存储架构设计报告

**版本：** V1.0
**日期：** 2025-11-23
**状态：** 最终定稿 (Final)

-----

## 1\. 执行摘要 (Executive Summary)

### 1.1 背景与痛点

当前 RAG（检索增强生成）业务面临海量多租户知识库（Knowledge Base, KB）的管理挑战。若采用传统的“一库一索引”模式，随着微型知识库数量增长（如 10万+），将导致 Elasticsearch 集群面临 **“分片爆炸” (Shard Explosion)** 问题，造成元数据压力过大、内存崩溃及资源浪费。

### 1.2 设计目标

构建一套 **“自适应混合存储架构 (Adaptive Hybrid Storage Architecture)”**。

1.  **成本优化：** 对 80% 的长尾微型知识库采用共享存储，极大幅度降低分片占用。
2.  **性能保障：** 对 20% 的大型/VIP 知识库采用独立存储，保障物理隔离与高性能。
3.  **自动化运维：** 实现从“共享”到“独立”的全生命周期自动托管，对上层业务透明。

-----

## 2\. 核心架构视图 (System Architecture)

### 2.1 顶层逻辑架构图

本架构引入了 **“路由层 (Router)”** 作为核心组件，通过元数据控制数据的读写流向。

```mermaid
graph TD
    User["客户端 / SDK"] --> API["RAG API 网关"]
    
    subgraph "核心服务层 (Core Service)"
        Router{"<b>智能路由 (Router)</b><br>判定读写策略"}
        MetaStore[("<b>MySQL 元数据中心</b><br>kb_metadata")]
        Monitor["容量监控 & 迁移服务"]
    end
    
    subgraph "向量存储层 (Vector Storage Engine)"
        direction TB
        
        subgraph "Tier 1: 共享孵化区 (Shared Zone)"
            SharedIdx1["Shared Index 2023-10<br>(只读/归档)"]
            SharedIdx2["Shared Index 2023-11<br>(<b>写入热点</b>)"]
            Note1["策略: Routing Key隔离<br>滚动创建, 物理合并"]
        end
        
        subgraph "Tier 2: 独立高性能区 (Dedicated Zone)"
            DedIdx1["Dedicated Index KB_A"]
            DedIdx2["Dedicated Index KB_B"]
            Note2["策略: 物理隔离<br>1 KB = 1 Index"]
        end
    end

    API --> Router
    Router -- "1.获取路由信息" --> MetaStore
    Router -- "2a. 路由策略=SHARED" --> SharedIdx2
    Router -- "2b. 路由策略=DEDICATED" --> DedIdx1
    
    Monitor -- "1. 监测阈值" --> Router
    Monitor -- "2. 触发数据搬迁" --> SharedIdx2
    Monitor -- "3. 写入新索引" --> DedIdx1
```

-----

## 3\. 详细设计方案 (Detailed Design)

### 3.1 存储策略设计 (Storage Strategy)

系统根据知识库的数据规模，将其划分为两种存储形态：

| 特性         | **模式 A：共享孵化 (Shared)**        | **模式 B：独立高性能 (Dedicated)** |
| :----------- | :----------------------------------- | :--------------------------------- |
| **适用场景** | 微型 KB、测试库、冷数据              | 大型 KB (\>10万向量)、VIP 客户     |
| **索引关系** | N 个 KB : 1 个物理 Index             | 1 个 KB : 1 个物理 Index           |
| **分片配置** | 2 Shards / 1 Replica (Rollover 滚动) | 1 Shard / 1 Replica (按需定制)     |
| **隔离方式** | 逻辑隔离 (`kb_id` 字段 + `_routing`) | 物理隔离 (Index 级别)              |
| **写入方式** | 写入当前活跃的 Write Alias           | 直接写入对应的 Index Name          |
| **清理策略** | 逻辑软删除 + 周期性 Reindex 压缩     | 物理删除 (Delete Index)            |

### 3.2 路由表 Schema 设计

元数据中心是整个架构的“大脑”。

```sql
CREATE TABLE `kb_metadata` (
  `kb_id` VARCHAR(64) NOT NULL PRIMARY KEY COMMENT '业务唯一ID',
  `index_policy` VARCHAR(20) NOT NULL DEFAULT 'SHARED' COMMENT '策略: SHARED/DEDICATED',
  `physical_index` VARCHAR(128) NOT NULL COMMENT '当前所在的ES物理索引名',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/MIGRATING/DELETED',
  `doc_count` INT UNSIGNED DEFAULT 0 COMMENT '当前文档数(用于触发迁移)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### 3.3 共享索引生命周期管理 (ILM)

为了解决共享索引无限增长和删除产生空洞的问题，采用 **Rollover (滚动)** 策略。

  * **命名规则：** `shared_kb_index-{yyyyMMdd}-{000001}`
  * **写入别名：** `shared_kb_write_alias`
  * **滚动条件 (Rollover Conditions)：**
    * `max_primary_shard_size`: **30GB** (单分片最佳性能区间)
    * `max_docs`: **20,000,000** (防止 Segment 过多)
    * `max_age`: **30d** (按月归档，便于清理)

-----

## 4\. 核心流程设计 (Key Workflows)

### 4.1 写入与路由流程

应用层不再直接操作索引名，而是通过 Router 动态获取。

```mermaid
sequenceDiagram
    participant Client
    participant Service as RAG Service
    participant DB as Metadata(MySQL)
    participant ES as Elasticsearch

    Client->>Service: 上传文档 (kb_1001)
    Service->>DB: SELECT physical_index, status FROM kb_metadata WHERE id='kb_1001'
    
    alt status == MIGRATING
        DB-->>Service: Status: MIGRATING
        Service-->>Client: 423 Locked (System Maintaining)
    else status == ACTIVE
        DB-->>Service: Index: shared_idx_005, Policy: SHARED
        Service->>ES: Index Document<br>(Index=shared_idx_005, <br>Routing=kb_1001)
        ES-->>Service: Success
        Service->>DB: UPDATE doc_count + 1
        
        opt 触发阈值检查 (Async)
            Service->>Service: Check if doc_count > 100,000
            Service->>Monitor: Fire Migration Event
        end
    end
```

### 4.2 自动化迁移流程 (Migration State Machine)

这是系统自适应的核心，负责将大库从共享区“晋升”到独立区。

```mermaid
stateDiagram-v2
    [*] --> ACTIVE : 初始状态 (共享)
    
    %% 只在语法位置使用一次冒号
    ACTIVE --> MIGRATING : 触发阈值 (>10万向量)<br/>Action 锁定写入 (Lock)
    
    state MIGRATING {
        [*] --> CreateIndex : 创建独立索引 (Dedicated)
        CreateIndex --> Reindex : 数据搬运<br/>Source Shared, Dest Dedicated
        Reindex --> Verify : 数据校验
    }
    
    MIGRATING --> ACTIVE_DEDICATED : 切换路由指针 (Swap)<br/>解锁写入 (Unlock)
    
    ACTIVE_DEDICATED --> [*] : 异步清理旧数据<br/>Delete by Query

```



**关键步骤说明：**

1.  **Lock (加锁)：** 将 DB 状态置为 `MIGRATING`，阻断由于用户上传导致的数据不一致。
2.  **Reindex (搬运)：** 使用 ES `_reindex` 接口，配合 `query: { term: { kb_id: ... } }` 筛选数据。
3.  **Swap (切换)：** 原子更新 DB 中的 `physical_index` 指向新索引，策略改为 `DEDICATED`。
4.  **Cleanup (清理)：** 异步对原共享索引执行 `delete_by_query`。

-----

## 5\. 容量规划与硬件建议 (Capacity Planning)

基于 **2TB 原始文本** (约 33.6亿 向量) 的规模，结合自适应架构的预估。

### 5.1 假设模型

  * **长尾效应：** 90% 的 KB 为微型库（合并存储），10% 为大型库（独立存储）。
  * **压缩比：** 共享索引极大地减少了分片空销（Overhead）。

### 5.2 节点规格推荐

| 角色                        | 配置规格                     | 数量           | 说明                                    |
| :-------------------------- | :--------------------------- | :------------- | :-------------------------------------- |
| **Master 节点**             | 8C / 16G RAM                 | 3 台           | 独立部署，保障集群稳定性                |
| **Data 节点 (Hot/Content)** | 32C / 64G RAM / 4TB NVMe SSD | **12 - 14 台** | 相比未优化的 27 台，节省约 **50%** 资源 |
| **Coordination 节点**       | 16C / 32G RAM                | 2 台           | 可选，用于分担高并发查询的聚合压力      |

### 5.3 JVM 配置建议

  * **Heap Size:** 30GB - 31GB (不要超过 32GB 及其 Compressed OOPS 阈值)。
  * **Off-heap:** 剩余内存留给 Lucene 用于 FST 缓存和文件系统缓存 (Page Cache)。

-----

## 6\. 风险管理与兜底 (Risk Management)

### 6.1 词频污染 (IDF Pollution)

  * **风险：** 共享索引中混合了不同领域的文本，导致 BM25 关键词打分偏差。
  * **对策：** 强制引入 **Reranker (重排序)** 模块。先 Recall Top 100，再由 Reranker 基于语义重排，完全规避 IDF 偏差。

### 6.2 共享索引碎片化

  * **风险：** 大量 KB 晋升或删除后，共享索引变成“瑞士奶酪”（充满空洞）。
  * **对策：** 部署 **"碎片整理 Worker"**。每周扫描存储利用率 \< 30% 的旧共享索引，将剩余的活跃 KB 迁移至新的紧凑索引，并删除旧索引。

-----

## 7\. 结论 (Conclusion)

本方案通过引入 **“元数据路由”** 和 **“自适应生命周期”**，成功解决了 RAG 场景下的多租户存储难题。它既保留了共享存储的低成本优势，又具备了应对业务增长的独立扩展能力。

该架构是一个 **高内聚、低耦合、可演进** 的系统，建议按照 Phase 1 (基础路由) -\> Phase 2 (自动迁移) -\> Phase 3 (碎片整理) 的节奏分步落地。