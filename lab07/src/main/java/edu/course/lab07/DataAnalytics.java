package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {
    public List<Observation> filterByStatus(List<Observation> data, String status) {
        return data.stream()
                .filter(item -> item.status().equals(status))
                .toList();
    }

    public List<String> sortedLabels(List<Observation> data) {
        return data.stream()
                .map(Observation::label)
                .map(label -> label.strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<Observation> data) {
        return data.stream()
                .collect(Collectors.groupingBy(Observation::source, Collectors.counting()));
    }

    public Optional<Observation> maxFeatures(List<Observation> data) {
        return data.stream()
                .max(Comparator.comparingInt(Observation::featureCount));
    }

    public List<Observation> sortBySourceAndLabel(List<Observation> data) {
        return data.stream()
                .sorted(Comparator.comparing(Observation::source).thenComparing(Observation::label))
                .toList();
    }

    public Map<String, Double> averageFeaturesBySource(List<Observation> data) {
        return data.stream()
                .collect(Collectors.groupingBy(Observation::source,
                        Collectors.averagingInt(Observation::featureCount)));
    }
}
