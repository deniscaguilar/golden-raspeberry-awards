package com.outsera.goldenraspberry.application.usecase;

import com.outsera.goldenraspberry.domain.entity.Movie;
import com.outsera.goldenraspberry.domain.entity.ProducerAwardInterval;
import com.outsera.goldenraspberry.domain.repository.MovieRepository;
import com.outsera.goldenraspberry.domain.usecase.GetProducerAwardIntervalsUseCase;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GetProducerAwardIntervalsUseCaseImpl implements GetProducerAwardIntervalsUseCase {

    private final MovieRepository movieRepository;

    public GetProducerAwardIntervalsUseCaseImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public Result execute() {
        List<Movie> winners = movieRepository.findAllWinners();

        Map<String, List<Integer>> winsByProducer = new HashMap<>();
        for (Movie movie : winners) {
            for (String producer : movie.producers()) {
                String normalizedName = producer.trim();
                winsByProducer
                        .computeIfAbsent(normalizedName, k -> new ArrayList<>())
                        .add(movie.year());
            }
        }

        List<ProducerAwardInterval> allIntervals = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> entry : winsByProducer.entrySet()) {
            List<Integer> years = entry.getValue().stream().sorted().collect(Collectors.toList());
            if (years.size() < 2) continue;

            for (int i = 0; i < years.size() - 1; i++) {
                int prev = years.get(i);
                int next = years.get(i + 1);
                allIntervals.add(new ProducerAwardInterval(entry.getKey(), next - prev, prev, next));
            }
        }

        if (allIntervals.isEmpty()) {
            return new Result(Collections.emptyList(), Collections.emptyList());
        }

        int minInterval = allIntervals.stream().mapToInt(ProducerAwardInterval::interval).min().orElse(0);
        int maxInterval = allIntervals.stream().mapToInt(ProducerAwardInterval::interval).max().orElse(0);

        List<ProducerAwardInterval> minList = allIntervals.stream()
                .filter(i -> i.interval() == minInterval)
                .collect(Collectors.toList());

        List<ProducerAwardInterval> maxList = allIntervals.stream()
                .filter(i -> i.interval() == maxInterval)
                .collect(Collectors.toList());

        return new Result(minList, maxList);
    }
}
