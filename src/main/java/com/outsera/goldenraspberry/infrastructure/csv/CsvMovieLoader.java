package com.outsera.goldenraspberry.infrastructure.csv;

import com.outsera.goldenraspberry.domain.entity.Movie;
import com.outsera.goldenraspberry.domain.repository.MovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Order(1)
public class CsvMovieLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CsvMovieLoader.class);

    private final MovieRepository movieRepository;

    @Value("${app.csv.path:movielist.csv}")
    private String csvPath;

    public CsvMovieLoader(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Loading movies from CSV: {}", csvPath);
        var resource = new ClassPathResource(csvPath);
        List<Movie> movies = new ArrayList<>();

        try (var reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] fields = line.split(";", -1);
                if (fields.length < 4) continue;

                int year = Integer.parseInt(fields[0].trim());
                String title = fields[1].trim();
                String studios = fields[2].trim();
                String prodRaw = fields[3].trim();
                boolean winner = fields.length >= 5 && fields[4].trim().equalsIgnoreCase("yes");

                movies.add(new Movie(null, year, title, studios, parseProducers(prodRaw), winner));
            }
        }

        movieRepository.saveAll(movies);
        log.info("Loaded {} movies from CSV.", movies.size());
    }

    public List<String> parseProducers(String raw) {
        String normalized = raw
                .replaceAll(",\\s+and\\s+", "|")
                .replaceAll("\\s+and\\s+", "|")
                .replaceAll(",", "|");

        return Arrays.stream(normalized.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
    }
}