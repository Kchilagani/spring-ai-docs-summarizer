package dev.vamshi.docs;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class SearchController {
    record Query(String question) {}
    record Passage(String documentId, String text) {}
    record Match(Passage passage, int score) {}

    private static final List<Passage> RUNBOOK = List.of(
        new Passage("client-retry", "Retry a failed GET request once when the upstream service returns 503."),
        new Passage("client-timeout", "Cancel the request when the upstream service takes longer than two seconds."),
        new Passage("cache-policy", "Cache successful responses for sixty seconds. Evict the entry after a configuration change.")
    );
    private static final Set<String> STOP_WORDS = Set.of(
        "a", "an", "and", "are", "at", "do", "does", "for", "how", "in", "is",
        "of", "on", "the", "to", "what", "when", "which", "with"
    );

    @PostMapping("/api/search")
    public List<Passage> search(@RequestBody Query query) {
        if (query.question() == null || query.question().isBlank() || query.question().length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a question of 1 to 500 characters.");
        }
        Set<String> terms = tokens(query.question());
        return RUNBOOK.stream()
            .map(passage -> new Match(passage, score(passage, terms)))
            .filter(match -> match.score() > 0)
            .sorted(Comparator.comparingInt(Match::score).reversed()
                .thenComparing(match -> match.passage().documentId()))
            .map(Match::passage)
            .toList();
    }

    private static int score(Passage passage, Set<String> queryTerms) {
        Set<String> words = tokens(passage.text());
        words.retainAll(queryTerms);
        return words.size();
    }

    private static Set<String> tokens(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
            .filter(word -> !word.isEmpty() && !STOP_WORDS.contains(word))
            .collect(Collectors.toCollection(java.util.HashSet::new));
    }
}
