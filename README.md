# Adaptive RAG Knowledge Base Architecture POC

This project is a Proof of Concept (POC) for an Adaptive RAG (Retrieval-Augmented Generation) Knowledge Base Architecture. It demonstrates how to manage knowledge bases efficiently using Elasticsearch and Spring Boot.

## Features

- **Multi-tenancy**: Supports multiple knowledge bases.
- **Adaptive Indexing**: Starts with a shared index and automatically promotes large knowledge bases to dedicated indices.
- **Lifecycle Management**: Uses Elasticsearch ILM (Index Lifecycle Management) for data retention and rollover.
- **Vector Search**: Includes a simple vector field setup for semantic search capabilities.

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
- **Maven** 3.6 or higher
- **Docker** and **Docker Compose** (for running Elasticsearch and MySQL)

## Getting Started

### 1. Start Infrastructure

Use Docker Compose to start the required services (Elasticsearch and MySQL):

```bash
docker-compose up -d
```

Wait for a few moments for the services to fully start.

### 2. Build the Application

Build the project using Maven:

```bash
mvn clean package
```

### 3. Run the Application

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

The application will start on port `8080`.

## Configuration

The application is configured via `src/main/resources/application.properties`. Key configurations include:

- **Database Connection**: MySQL settings.
- **Elasticsearch Connection**: URL and connection details.
- **RAG Settings**: Thresholds for migration and index patterns.

## Usage

(Add API documentation or usage examples here)

## Contributing

1. Fork the repository.
2. Create a new branch (`git checkout -b feature/your-feature`).
3. Commit your changes (`git commit -m 'Add some feature'`).
4. Push to the branch (`git push origin feature/your-feature`).
5. Open a Pull Request.
