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
        List<Movie> winners = fetchWinners();
        Map<String, List<Integer>> winsByProducer = groupWinsByProducer(winners);
        List<ProducerAwardInterval> allIntervals = calculateAllIntervals(winsByProducer);
        return buildResult(allIntervals);
    }

    private List<Movie> fetchWinners() {
        return movieRepository.findAllWinners();
    }

    private Map<String, List<Integer>> groupWinsByProducer(List<Movie> winners) {
        return winners.stream()
                .flatMap(movie -> movie.producers().stream()
                        .map(producer -> Map.entry(producer.trim(), movie.year())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));
    }

    private List<ProducerAwardInterval> calculateAllIntervals(Map<String, List<Integer>> winsByProducer) {
        return winsByProducer.entrySet().stream()
                .filter(entry -> entry.getValue().size() >= 2)
                .flatMap(entry -> calculateIntervalsForProducer(entry.getKey(), entry.getValue()).stream())
                .toList();
    }

    private List<ProducerAwardInterval> calculateIntervalsForProducer(String producer, List<Integer> years) {
        List<Integer> sortedYears = years.stream().sorted().toList();
        List<ProducerAwardInterval> intervals = new ArrayList<>();
        for (int i = 0; i < sortedYears.size() - 1; i++) {
            int prev = sortedYears.get(i);
            int next = sortedYears.get(i + 1);
            intervals.add(new ProducerAwardInterval(producer, next - prev, prev, next));
        }
        return intervals;
    }

    private Result buildResult(List<ProducerAwardInterval> allIntervals) {
        if (allIntervals.isEmpty()) {
            return new Result(Collections.emptyList(), Collections.emptyList());
        }

        int minInterval = findMinInterval(allIntervals);
        int maxInterval = findMaxInterval(allIntervals);

        List<ProducerAwardInterval> minList = filterByInterval(allIntervals, minInterval);
        List<ProducerAwardInterval> maxList = filterByInterval(allIntervals, maxInterval);

        return new Result(minList, maxList);
    }

    private int findMinInterval(List<ProducerAwardInterval> intervals) {
        return intervals.stream().mapToInt(ProducerAwardInterval::interval).min().orElse(0);
    }

    private int findMaxInterval(List<ProducerAwardInterval> intervals) {
        return intervals.stream().mapToInt(ProducerAwardInterval::interval).max().orElse(0);
    }

    private List<ProducerAwardInterval> filterByInterval(List<ProducerAwardInterval> intervals, int interval) {
        return intervals.stream()
                .filter(i -> i.interval() == interval)
                .collect(Collectors.toList());
    }
}
