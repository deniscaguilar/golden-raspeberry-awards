package com.outsera.goldenraspberry.infrastructure.persistence.repository;

import com.outsera.goldenraspberry.domain.entity.Movie;
import com.outsera.goldenraspberry.infrastructure.persistence.mapper.MovieMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MovieRepositoryAdapter implements com.outsera.goldenraspberry.domain.repository.MovieRepository {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    public MovieRepositoryAdapter(MovieRepository movieRepository, MovieMapper movieMapper) {
        this.movieRepository = movieRepository;
        this.movieMapper = movieMapper;
    }

    @Override
    public void saveAll(List<Movie> movies) {
        var jpaEntities = movies.stream()
                .map(movieMapper::toJpa)
                .collect(Collectors.toList());
        movieRepository.saveAll(jpaEntities);
    }

    @Override
    public List<Movie> findAllWinners() {
        return movieMapper.toDomainList(movieRepository.findByWinnerTrue());
    }
}
