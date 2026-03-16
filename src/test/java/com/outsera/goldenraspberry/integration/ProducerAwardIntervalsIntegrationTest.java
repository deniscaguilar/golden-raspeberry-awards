package com.outsera.goldenraspberry.integration;

import com.outsera.goldenraspberry.application.dto.ProducerAwardIntervalsResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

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

        int minInterval = body.min().getFirst().interval();
        assertThat(body.min()).allMatch(p -> p.interval() == minInterval);
        assertThat(body.min()).allMatch(p -> p.followingWin() - p.previousWin() == p.interval());
        assertThat(minInterval).isEqualTo(1);
    }

    @Test
    void shouldReturnCorrectMaxInterval() {
        ProducerAwardIntervalsResponse body = restTemplate.getForObject(
                url("/api/v1/movies/producers/award-intervals"),
                ProducerAwardIntervalsResponse.class);

        assertThat(body).isNotNull();

        int maxInterval = body.max().getFirst().interval();
        assertThat(body.max()).allMatch(p -> p.interval() == maxInterval);
        assertThat(body.max()).allMatch(p -> p.followingWin() - p.previousWin() == p.interval());
        assertThat(maxInterval).isEqualTo(13);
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
}
