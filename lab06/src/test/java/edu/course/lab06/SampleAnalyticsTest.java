package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class SampleAnalyticsTest {
    private final DataSample first = new DataSample("S-103", "cat", "camera-2", 64, SampleStatus.READY);
    private final DataSample second = new DataSample("S-101", "dog", "camera-1", 128, SampleStatus.NEW);
    private final DataSample third = new DataSample("S-102", "cat", "camera-2", 64, SampleStatus.READY);
    private final List<DataSample> samples = List.of(first, second, third);

    @Test
    void countsObservationsByStatus() {
        assertEquals(Map.of(SampleStatus.READY, 2, SampleStatus.NEW, 1),
                SampleAnalytics.countByStatus(samples));
    }

    @Test
    void listsUniqueSourcesInFirstAppearanceOrder() {
        assertEquals(List.of("camera-2", "camera-1"),
                new ArrayList<>(SampleAnalytics.uniqueSources(samples)));
    }

    @Test
    void returnsNewListSortedByFeatureCountThenId() {
        List<DataSample> input = new ArrayList<>(samples);

        List<DataSample> sorted = SampleAnalytics.sortByFeatureCountAndId(input);

        assertNotSame(input, sorted);
        assertEquals(List.of(third, first, second), sorted);
        assertEquals(samples, input);
    }

    @Test
    void handlesEmptyInput() {
        assertEquals(Map.of(), SampleAnalytics.countByStatus(List.of()));
        assertEquals(Set.of(), SampleAnalytics.uniqueSources(List.of()));
        assertEquals(List.of(), SampleAnalytics.sortByFeatureCountAndId(List.of()));
    }
}
