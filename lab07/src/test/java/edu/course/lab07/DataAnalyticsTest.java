package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();
    private final Observation cat = new Observation("ready", "camera", "cat", 4);
    private final Observation dog = new Observation("new", "camera", "dog", 7);
    private final Observation bird = new Observation("ready", "web", " Bird ", 2);
    private final List<Observation> data = List.of(bird, dog, cat);

    @Test
    void preparesWordsWithoutChangingInput() {
        var words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        var copy = List.copyOf(words);
        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), StringPreparation.prepare(words));
        assertEquals(copy, words);
    }

    @Test
    void emptyInputGivesEmptyResults() {
        assertTrue(analytics.filterByStatus(List.of(), "ready").isEmpty());
        assertTrue(analytics.sortedLabels(List.of()).isEmpty());
        assertTrue(analytics.countBySource(List.of()).isEmpty());
        assertTrue(analytics.maxFeatures(List.of()).isEmpty());
        assertTrue(analytics.sortBySourceAndLabel(List.of()).isEmpty());
        assertTrue(analytics.averageFeaturesBySource(List.of()).isEmpty());
    }

    @Test
    void singleObservationIsMaximum() {
        assertEquals(cat, analytics.maxFeatures(List.of(cat)).orElseThrow());
        assertTrue(analytics.filterByStatus(List.of(cat), "new").isEmpty());
    }

    @Test
    void filtersInInputOrderAndFindsMaximum() {
        assertEquals(List.of(bird, cat), analytics.filterByStatus(data, "ready"));
        assertEquals(dog, analytics.maxFeatures(data).orElseThrow());
    }

    @Test
    void groupsBySource() {
        assertEquals(Map.of("camera", 2L, "web", 1L), analytics.countBySource(data));
        assertEquals(Map.of("camera", 5.5, "web", 2.0), analytics.averageFeaturesBySource(data));
    }

    @Test
    void normalizesBeforeSortingAndKeepsDuplicates() {
        assertEquals(List.of("bird", "cat", "cat", "dog"),
                analytics.sortedLabels(List.of(cat, dog, bird, cat)));
    }

    @Test
    void breaksSourceTiesByLabelAndPreservesInput() {
        var input = new ArrayList<>(data);
        var copy = List.copyOf(input);
        assertEquals(List.of(cat, dog, bird), analytics.sortBySourceAndLabel(input));
        analytics.filterByStatus(input, "ready");
        analytics.sortedLabels(input);
        analytics.countBySource(input);
        analytics.maxFeatures(input);
        analytics.averageFeaturesBySource(input);
        assertEquals(copy, input);
    }
}
