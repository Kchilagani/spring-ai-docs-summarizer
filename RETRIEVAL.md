# Comparing two ways to search a runbook

Open src/main/resources/static/compare.html directly or visit /compare.html with Spring Boot running. Run `node --test retrieval.test.cjs` from the repository root using Node 22+. No dependencies or credentials required.

The offline demo uses a snapshot of SearchController at c014419. Both strategies read the same three passages. The baseline counts distinct shared words. The second strategy maps phrases to seven binary features and ranks by cosine similarity. A zero vector gives no result. Ties use document ID. The scores measure different things, so compare the top source.

“Should I try again after an outage?” shares only “after” with the cache policy. The second method recognizes retry and failure, retrieving client-retry. Changing “after” to “following” removes even the spurious keyword match.

These are designed examples. The dictionary misses unfamiliar phrases and ignores negation. Retrieval alone cannot establish that a retry is safe. Read the original constraints in the returned passage. Keep the fixture synchronized with the controller when editing the runbooks.

## Reproduce the browser checks

Run `node --test browser.test.cjs` with Google Chrome on PATH as google-chrome. This opens a temporary copy at two requested window sizes, clicks all five examples and submits a custom question. GitHub Actions runs both suites on pushes and pull requests.
