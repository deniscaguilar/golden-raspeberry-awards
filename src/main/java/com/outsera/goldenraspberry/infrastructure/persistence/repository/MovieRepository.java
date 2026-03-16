package com.outsera.goldenraspberry.infrastructure.persistence.repository;

import com.outsera.goldenraspberry.infrastructure.persistence.entity.MovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

    List<MovieEntity> findByWinnerTrue();
}
