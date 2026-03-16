package com.outsera.goldenraspberry.domain.repository;

import com.outsera.goldenraspberry.domain.entity.Movie;

import java.util.List;

public interface MovieRepository {

    void saveAll(List<Movie> movies);

    List<Movie> findAllWinners();
}
