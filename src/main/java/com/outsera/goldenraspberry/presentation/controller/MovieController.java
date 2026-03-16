package com.outsera.goldenraspberry.presentation.controller;

import com.outsera.goldenraspberry.application.dto.ProducerAwardIntervalsResponse;
import com.outsera.goldenraspberry.application.dto.ProducerAwardIntervalsResponse.ProducerIntervalDTO;
import com.outsera.goldenraspberry.domain.usecase.GetProducerAwardIntervalsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {

    private final GetProducerAwardIntervalsUseCase getProducerAwardIntervalsUseCase;

    public MovieController(GetProducerAwardIntervalsUseCase getProducerAwardIntervalsUseCase) {
        this.getProducerAwardIntervalsUseCase = getProducerAwardIntervalsUseCase;
    }

    @GetMapping("/producers/award-intervals")
    public ResponseEntity<ProducerAwardIntervalsResponse> getAwardIntervals() {
        var result = getProducerAwardIntervalsUseCase.execute();

        var response = new ProducerAwardIntervalsResponse(
                toDto(result.min()),
                toDto(result.max())
        );

        return ResponseEntity.ok(response);
    }

    private List<ProducerIntervalDTO> toDto(
            List<com.outsera.goldenraspberry.domain.entity.ProducerAwardInterval> intervals) {
        return intervals.stream()
                .map(i -> new ProducerIntervalDTO(
                        i.producer(),
                        i.interval(),
                        i.previousWin(),
                        i.followingWin()))
                .collect(Collectors.toList());
    }
}
