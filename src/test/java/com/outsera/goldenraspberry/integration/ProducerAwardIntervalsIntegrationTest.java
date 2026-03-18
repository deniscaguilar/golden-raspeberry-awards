package com.outsera.goldenraspberry.integration;

import com.outsera.goldenraspberry.application.dto.ProducerAwardIntervalsResponse;
import com.outsera.goldenraspberry.domain.entity.Movie;
import com.outsera.goldenraspberry.domain.entity.ProducerAwardInterval;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProducerAwardIntervalsIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void shouldReturnHttpOk() {
        ResponseEntity<ProducerAwardIntervalsResponse> response = restTemplate.getForEntity(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void shouldReturnNonEmptyMinAndMax() {
        ProducerAwardIntervalsResponse body = restTemplate.getForObject(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(body).isNotNull();
        assertThat(body.min()).isNotEmpty();
        assertThat(body.max()).isNotEmpty();
    }

    @Test
    void shouldReturnCorrectMinInterval() {
        ProducerAwardIntervalsResponse body = restTemplate.getForObject(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(body).isNotNull();

        var expected = computeExpectedIntervals();
        int expectedMin = expected.minInterval();

        int minInterval = body.min().getFirst().interval();
        assertThat(body.min()).allMatch(p -> p.interval() == minInterval);
        assertThat(body.min()).allMatch(p -> p.followingWin() - p.previousWin() == p.interval());
        assertThat(minInterval).isEqualTo(expectedMin);
    }

    @Test
    void shouldReturnCorrectMaxInterval() {
        ProducerAwardIntervalsResponse body = restTemplate.getForObject(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(body).isNotNull();

        var expected = computeExpectedIntervals();
        int expectedMax = expected.maxInterval();

        int maxInterval = body.max().getFirst().interval();
        assertThat(body.max()).allMatch(p -> p.interval() == maxInterval);
        assertThat(body.max()).allMatch(p -> p.followingWin() - p.previousWin() == p.interval());
        assertThat(maxInterval).isEqualTo(expectedMax);
    }

    @Test
    void shouldHaveValidProducerNamesInAllEntries() {
        ProducerAwardIntervalsResponse body = restTemplate.getForObject(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(body).isNotNull();

        body.min().forEach(p -> {
            assertThat(p.producer()).isNotBlank();
            assertThat(p.previousWin()).isPositive();
            assertThat(p.followingWin()).isGreaterThan(p.previousWin());
        });

        body.max().forEach(p -> {
            assertThat(p.producer()).isNotBlank();
            assertThat(p.previousWin()).isPositive();
            assertThat(p.followingWin()).isGreaterThan(p.previousWin());
        });
    }

    @Test
    void minIntervalShouldBeLessThanOrEqualToMaxInterval() {
        ProducerAwardIntervalsResponse body = restTemplate.getForObject(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(body).isNotNull();

        int min = body.min().getFirst().interval();
        int max = body.max().getFirst().interval();

        assertThat(min).isLessThanOrEqualTo(max);
    }

    private record ExpectedIntervals(int minInterval, int maxInterval) {}

    private ExpectedIntervals computeExpectedIntervals() {
        try {
            List<Movie> movies = loadMoviesFromCsv("movielist.csv");
            List<Movie> winners = movies.stream().filter(Movie::winner).toList();

            Map<String, List<Integer>> winsByProducer = winners.stream()
                    .flatMap(movie -> movie.producers().stream()
                            .map(producer -> Map.entry(producer.trim(), movie.year())))
                    .collect(Collectors.groupingBy(
                            Map.Entry::getKey,
                            Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                    ));

            List<ProducerAwardInterval> allIntervals = winsByProducer.entrySet().stream()
                    .filter(entry -> entry.getValue().size() >= 2)
                    .flatMap(entry -> {
                        List<Integer> years = entry.getValue().stream().sorted().toList();
                        List<ProducerAwardInterval> intervals = new ArrayList<>();
                        for (int i = 0; i < years.size() - 1; i++) {
                            int prev = years.get(i);
                            int next = years.get(i + 1);
                            intervals.add(new ProducerAwardInterval(entry.getKey(), next - prev, prev, next));
                        }
                        return intervals.stream();
                    })
                    .toList();

            if (allIntervals.isEmpty()) {
                return new ExpectedIntervals(0, 0);
            }

            int minInterval = allIntervals.stream().mapToInt(ProducerAwardInterval::interval).min().orElse(0);
            int maxInterval = allIntervals.stream().mapToInt(ProducerAwardInterval::interval).max().orElse(0);

            return new ExpectedIntervals(minInterval, maxInterval);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<Movie> loadMoviesFromCsv(String csvPath) throws Exception {
        var resource = new ClassPathResource(csvPath);
        List<Movie> movies = new ArrayList<>();

        try (var reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] fields = line.split(";", -1);
                if (fields.length < 4) continue;

                int year = Integer.parseInt(fields[0].trim());
                String title = fields[1].trim();
                String studios = fields[2].trim();
                String prodRaw = fields[3].trim();
                boolean winner = fields.length >= 5 && fields[4].trim().equalsIgnoreCase("yes");

                movies.add(new Movie(null, year, title, studios, parseProducers(prodRaw), winner));
            }
        }

        return movies;
    }

    private List<String> parseProducers(String raw) {
        String normalized = raw
                .replaceAll(",\\s+and\\s+", "|")
                .replaceAll("\\s+and\\s+", "|")
                .replaceAll(",", "|");

        return Arrays.stream(normalized.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
    }
}
