"""Compare MiniLM with the two offline strategies on identical inputs."""
import json
import os
import subprocess
from pathlib import Path

from fastembed import TextEmbedding

cases = [
    ("Should I try again after an outage?", "client-retry"),
    ("Should I abort if it is slow?", "client-timeout"),
    ("Invalidate stored results if settings shift", "cache-policy"),
    ("When does the client retry a failed request?", "client-retry"),
    ("How long before we cut off a delayed call?", "client-timeout"),
    ("When must we remove previously saved data?", "cache-policy"),
    ("Rotate signing certificates", None),
]
# Use the exact fixture and ranking functions exercised by browser tests.
script = """
const html=require('fs').readFileSync('src/main/resources/static/compare.html','utf8');
const code=html.split('<script>')[1].split('</script>')[0];
const {docs,rank}=require('vm').runInNewContext(code+';({docs,rank})');
const rows=JSON.parse(process.argv[1]).map(q=>[false,true].map(m=>rank(q,m)[0]?.id));
console.log(JSON.stringify({docs,rows}));
"""
data = json.loads(subprocess.check_output(
    ["node", "-e", script, json.dumps([q for q, _ in cases])], text=True
))
docs = data["docs"]
model = TextEmbedding(model_name="sentence-transformers/all-MiniLM-L6-v2")
vectors = list(model.embed([text for _, text in docs] + [q for q, _ in cases]))
threshold = 0.20
lines = ["## Runbook retrieval experiment", "",
         "|Question|Expected|Keywords|Rules|MiniLM|Best cosine|",
         "|---|---|---|---|---|---|"]
hits = [0, 0, 0]
for i, (question, expected) in enumerate(cases):
    query = vectors[len(docs) + i]
    score, best = max((float(query @ vectors[j]), key)
                      for j, (key, _) in enumerate(docs))
    answers = data["rows"][i] + [best if score >= threshold else None]
    for j, answer in enumerate(answers):
        hits[j] += int(answer == expected)
    cells = [question, expected, *answers, f"{score:.3f}"]
    lines.append("|" + "|".join(x or "—" for x in cells) + "|")
lines += ["", "Correct decisions including abstention (out of 7) · " +
          " / ".join(f"{n} {h}" for n, h in zip(["Keywords", "Rules", "MiniLM"], hits)),
          "", "MiniLM abstains below 0.20. This illustrative cutoff has not been calibrated."]
report = "\n".join(lines)
print(report)
if "GITHUB_STEP_SUMMARY" in os.environ:
    with Path(os.environ["GITHUB_STEP_SUMMARY"]).open("a", encoding="utf8") as output:
        print(report, file=output)
