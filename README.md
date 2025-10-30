# RAG Demo

基于 Spring Boot 3 + JDK 17 的分层 RAG Demo，演示如何围绕知识库构建创建、入库、检索等核心业务，并同时支持多种关系型数据库（MySQL、PostgreSQL）和多种向量数据库（Elasticsearch、OpenSearch、Milvus）。

## 模块结构

```
rag-demo (parent)
├── rag-domain          // 纯领域模型与接口定义
├── rag-infrastructure  // 基础设施实现：JPA 仓储、向量库适配器
├── rag-application     // 应用服务，编排业务用例
└── rag-api             // Web 层 (Spring Boot) 暴露 REST API
```

- **领域层 (`rag-domain`)**：包含 `KnowledgeBase` 聚合、`KnowledgeBaseRepository` 接口以及向量检索相关接口（`VectorStoreClient` 等），对具体技术栈无依赖。
- **基础设施层 (`rag-infrastructure`)**：使用 Spring Data JPA 将领域仓储接口落地到关系型数据库，引入 `VectorStoreClientFactory` 的默认实现，并提供针对 Elasticsearch/OpenSearch/Milvus 的示例适配（此处以内存向量库模拟，实际项目可更换为真实 SDK）。
- **应用层 (`rag-application`)**：暴露用例服务 `KnowledgeBaseApplicationService`，协调领域对象、仓储与向量库，实现知识库创建、向量入库、向量检索等场景。
- **接口层 (`rag-api`)**：Spring MVC 控制器与请求/响应 DTO，对外提供 RESTful API。

## 快速运行

> 默认 profile 使用内存 H2 数据库，便于快速体验。

```bash
mvn -pl rag-api spring-boot:run
```

可通过以下接口体验：

- `POST /api/v1/knowledge-bases` 创建知识库
- `GET /api/v1/knowledge-bases` 查询知识库列表
- `POST /api/v1/knowledge-bases/{id}/documents` 向知识库入库切片向量
- `POST /api/v1/knowledge-bases/{id}/search` 依据向量进行语义检索

示例请求体可参考 `rag-api` 模块下的请求 DTO。

## 切换关系型数据库

根据部署环境在 `rag-api/src/main/resources` 下选择对应的 profile：

- `application-mysql.yml`：MySQL 连接配置
- `application-postgres.yml`：PostgreSQL 连接配置

运行时通过 `SPRING_PROFILES_ACTIVE` 指定：

```bash
SPRING_PROFILES_ACTIVE=mysql mvn -pl rag-api spring-boot:run
```

向量库适配器通过 `VectorStoreClientFactory` 解耦，目前提供了模拟实现。接入真实的 Elasticsearch/OpenSearch/Milvus 时，只需：

1. 在 `rag-infrastructure` 新增对应的 `RegisteredVectorStoreClient` 实现；
2. 在 `VectorStoreClientConfiguration` 中注入真实客户端；
3. 更新 `knowledge_base_vector_bindings` 表中存储的连接参数。

知识库表结构使用 JPA 自动建模，核心字段包括名称、描述、默认向量库类型以及向量库绑定信息，其中绑定信息允许为同一个知识库挂接多种向量库实例。

## 后续扩展

- 将内存向量库替换为真实 SDK，实现向量写入、检索和管理；
- 引入认证授权、租户隔离等横切能力；
- 使用 Testcontainers 编写跨数据库集成测试，验证 MySQL/PostgreSQL 行为一致性；
- 若需要复杂的工作流，可在应用层引入异步事件或任务编排机制。

