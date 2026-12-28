# Runbook search

Find the exact instruction behind an engineering question. This independent Java 21 and Spring Boot project ships with three original runbook passages covering retries, timeouts, and caching. The browser form and REST endpoint use the same search implementation.

## What happens when the wording changes?

“Should I try again after an outage?” matches the cache policy on just one word, “after”. Both the rule-based search and MiniLM find the retry passage instead. Read the passage before acting. Its advice applies to a failed GET returning 503.

[Download the offline comparison](https://github.com/Kchilagani/spring-ai-docs-summarizer/raw/refs/heads/main/src/main/resources/static/compare.html) and open it in a browser, or visit [/compare.html](http://localhost:8080/compare.html) while the service runs. The page compares keywords with hand-written concepts. MiniLM runs separately in [semantic.py](semantic.py).

| Strategy | Correct decisions out of 7 |
| --- | ---: |
| Shared keywords | 2 |
| Hand-written concepts | 5 |
| MiniLM embeddings | 7 |

[Inspect every prediction and cosine score](https://github.com/Kchilagani/spring-ai-docs-summarizer/actions/runs/52203461722). These seven examples include one unrelated question where returning nothing is correct. The sample is small and the 0.20 cutoff is uncalibrated. The weakest correct match scored 0.218, close to the cutoff.

To reproduce the model run, use Python 3.11 in a fresh virtual environment and Node.js 22. Run `python -m pip install fastembed==0.7.3` followed by `python semantic.py`. The first run downloads MiniLM. See [the experiment guide](RETRIEVAL.md) for offline and browser tests.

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

The API returns source passages. The separate experiments below compare retrieval strategies before adding generated summaries.

## Tests

The Spring integration tests send HTTP requests through MockMvc and check the top source and exact passage, an unrelated question, and blank input. GitHub Actions runs Maven verification on Java 21.
