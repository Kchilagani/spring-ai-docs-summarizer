# Runbook search

Find the exact instruction behind an engineering question. This independent Java 21 and Spring Boot project ships with three original runbook passages covering retries, timeouts, and caching. The browser form and REST endpoint use the same search implementation.

## Try it locally

Install a Java 21 JDK and Maven 3.9 or newer. From the repository root, run:

```sh
mvn test
mvn spring-boot:run
```

Open http://localhost:8080 and submit the prefilled question, “When does the client retry a failed request?” The first result should be:

> **client-retry** · Retry a failed GET request once when the upstream service returns 503.

For an empty result, try “Rotate signing certificates”.

## HTTP interface

```sh
curl -X POST http://localhost:8080/api/search \
  -H 'Content-Type: application/json' \
  -d '{"question":"When does the client retry a failed request?"}'
```

The response is an ordered JSON array. Each result contains a stable document ID and its original passage. Missing, blank, or oversized questions return HTTP 400. The limit is 500 characters.

## How retrieval works

The service lowercases the question and passages, drops common words and counts distinct shared terms. More matches rank higher. Equal scores use document ID order. The retry example also returns the timeout passage because both mention a request.

This first milestone establishes a repeatable keyword baseline. A question phrased entirely with synonyms can miss relevant passages. A future semantic retriever can be evaluated against the same examples before adding model-generated summaries.

## Tests

The Spring integration tests send HTTP requests through MockMvc and check the top source and exact passage, an unrelated question, and blank input. GitHub Actions runs Maven verification on Java 21.
