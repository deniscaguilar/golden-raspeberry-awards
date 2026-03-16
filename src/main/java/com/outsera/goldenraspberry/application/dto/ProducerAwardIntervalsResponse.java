package com.outsera.goldenraspberry.application.dto;

import java.util.List;

public record ProducerAwardIntervalsResponse(
        List<ProducerIntervalDTO> min,
        List<ProducerIntervalDTO> max
) {
    public record ProducerIntervalDTO(
            String producer,
            int interval,
            int previousWin,
            int followingWin
    ) {
    }
}
