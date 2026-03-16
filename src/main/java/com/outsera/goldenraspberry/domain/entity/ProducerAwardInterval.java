package com.outsera.goldenraspberry.domain.entity;

public record ProducerAwardInterval(
        String producer,
        int interval,
        int previousWin,
        int followingWin
) {
}
