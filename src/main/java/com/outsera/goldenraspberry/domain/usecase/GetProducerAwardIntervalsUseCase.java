package com.outsera.goldenraspberry.domain.usecase;

import com.outsera.goldenraspberry.domain.entity.ProducerAwardInterval;

import java.util.List;

public interface GetProducerAwardIntervalsUseCase {

    Result execute();

    record Result(List<ProducerAwardInterval> min, List<ProducerAwardInterval> max) {
    }
}
