package com.outsera.goldenraspberry.unit;

import com.outsera.goldenraspberry.domain.repository.MovieRepository;
import com.outsera.goldenraspberry.infrastructure.csv.CsvMovieLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CsvMovieLoaderProducerParsingTest {

    private CsvMovieLoader loader;

    @BeforeEach
    void setUp() {
        loader = new CsvMovieLoader(mock(MovieRepository.class));
    }

    @Test
    void shouldParseSingleProducer() {
        List<String> result = loader.parseProducers("Allan Carr");
        assertThat(result).containsExactly("Allan Carr");
    }

    @Test
    void shouldSplitByAnd() {
        List<String> result = loader.parseProducers("Producer A and Producer B");
        assertThat(result).containsExactly("Producer A", "Producer B");
    }

    @Test
    void shouldSplitByCommaAndAnd() {
        List<String> result = loader.parseProducers("Producer A, Producer B and Producer C");
        assertThat(result).containsExactly("Producer A", "Producer B", "Producer C");
    }

    @Test
    void shouldSplitByCommaAndSpaceAnd() {
        List<String> result = loader.parseProducers("Producer A, Producer B, and Producer C");
        assertThat(result).containsExactly("Producer A", "Producer B", "Producer C");
    }

    @Test
    void shouldTrimWhitespace() {
        List<String> result = loader.parseProducers("  Producer A  and  Producer B  ");
        assertThat(result).containsExactly("Producer A", "Producer B");
    }

    @Test
    void shouldHandleOnlyCommas() {
        List<String> result = loader.parseProducers("Producer A, Producer B, Producer C");
        assertThat(result).containsExactly("Producer A", "Producer B", "Producer C");
    }
}
