package com.outsera.goldenraspberry.domain.entity;

import java.util.List;

public record Movie(
        Long id,
        int year,
        String title,
        String studios,
        List<String> producers,
        boolean winner
) {
}
