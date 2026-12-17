# Employee Information Search Using Embeddings

A Core Java console application that searches employee information using
natural-language queries. Instead of exact keyword matching, employee records
are converted into vector embeddings with LangChain4j + Ollama, and queries are
matched by semantic similarity.

Implements: <https://github.com/dbhapkar/employeeInformationSearch_using_Embedding/issues/1>

## Tech stack

- Java 21 (Core Java only)
- [LangChain4j](https://docs.langchain4j.dev/) — embedding models & embedding store
- [Ollama](https://ollama.com/) — local models: `nomic-embed-text` (embeddings)
  and `llama3.2:3b` (answers)
- Maven — build & dependency management

## How it works

1. A sample dataset of employees (ID, name, department, designation, skills)
   is defined in `EmployeeDataset`.
2. Each employee is converted to a `TextSegment` (fields also stored as metadata)
   prefixed with `search_document:` (required by nomic embedding models).
3. `OllamaEmbeddingModel` embeds all segments and they are stored in an
   `InMemoryEmbeddingStore`.
4. A REPL accepts natural-language questions (up to 10 per session), embeds each
   query with the `search_query:` prefix, and retrieves matching records by
   cosine similarity.
5. The matched records are passed as context to `OllamaChatModel`, which answers
   the specific question asked (e.g. "list all departments" → department names
   only, not full records).

## Prerequisites

```bash
# Install Ollama, then pull the models
ollama pull nomic-embed-text   # embeddings
ollama pull llama3.2:3b        # answer generation
```

Ollama must be running (it listens on `http://localhost:11434` by default).

## Run

```bash
mvn compile exec:java
```

Then type queries at the `search>` prompt, e.g.:

```
search> who knows machine learning?
search> someone good at cloud infrastructure and deployments
search> who handles hiring?
search> exit
```

## Configuration

| Environment variable        | Default                  | Description              |
|-----------------------------|--------------------------|--------------------------|
| `OLLAMA_BASE_URL`           | `http://localhost:11434` | Ollama server URL        |
| `OLLAMA_EMBEDDING_MODEL`    | `nomic-embed-text`       | Ollama embedding model   |
| `OLLAMA_CHAT_MODEL`         | `llama3.2:3b`            | Ollama chat model        |

## Project layout

```
src/main/java/com/example/employeesearch/
├── Employee.java          # record: id, name, department, designation, skills
├── EmployeeDataset.java   # sample dataset (12 employees)
└── EmployeeSearchApp.java # embedding pipeline + interactive search REPL
```
