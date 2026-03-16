package com.outsera.goldenraspberry.infrastructure.persistence.mapper;

import com.outsera.goldenraspberry.domain.entity.Movie;
import com.outsera.goldenraspberry.infrastructure.persistence.entity.MovieEntity;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MovieMapper {

    private static final String PRODUCER_DELIMITER = "\\|";
    private static final String PRODUCER_JOIN = "|";

    public MovieEntity toJpa(Movie movie) {
        String producersStr = String.join(PRODUCER_JOIN, movie.producers());
        return new MovieEntity(
                movie.year(),
                movie.title(),
                movie.studios(),
                producersStr,
                movie.winner()
        );
    }

    public Movie toDomain(MovieEntity jpa) {
        List<String> producers = Arrays.stream(jpa.getProducers().split(PRODUCER_DELIMITER))
                .map(String::trim)
                .collect(Collectors.toList());
        return new Movie(jpa.getId(), jpa.getYear(), jpa.getTitle(), jpa.getStudios(), producers, jpa.isWinner());
    }

    public List<Movie> toDomainList(List<MovieEntity> entities) {
        return entities.stream().map(this::toDomain).collect(Collectors.toList());
    }
}
