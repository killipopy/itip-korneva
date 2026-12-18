package edu.course.lab08;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class BatchProcessorTest {
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final BatchProcessor<double[], PartitionStats> processor = new BatchProcessor<>();

    @AfterEach
    void shutdownExecutor() throws InterruptedException {
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void preparationReturnsValuesInSubmissionOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), ExecutorPreparation.runTasks());
    }

    @Test
    void emptyBatch() throws InterruptedException {
        assertTrue(processor.processSequentially(List.of(), PartitionStats::calculate).isEmpty());
        assertTrue(processor.processConcurrently(List.of(), PartitionStats::calculate, executor).isEmpty());
    }

    @Test
    void computesStatisticsWithoutChangingInputs() throws Exception {
        double[] first = {3, -2};
        double[] second = {6};
        var inputs = new ArrayList<>(List.of(first, second));
        var copy = List.copyOf(inputs);

        var sequential = processor.processSequentially(inputs, PartitionStats::calculate);
        var concurrent = processor.processConcurrently(inputs, PartitionStats::calculate, executor);
        for (var results : List.of(sequential, concurrent)) {
            assertEquals(2, results.size());
            assertEquals(new PartitionStats(1, 0.5), results.get(0).value());
            assertEquals(new PartitionStats(6, 6), results.get(1).value());
        }
        assertEquals(copy, inputs);
        assertArrayEquals(new double[]{3, -2}, first);
        assertArrayEquals(new double[]{6}, second);
        assertFalse(executor.isShutdown());
        assertEquals(42, executor.submit(() -> 42).get());
    }

    @Test
    void keepsSuccessesAroundInvalidPartition() throws InterruptedException {
        var inputs = List.of(new double[]{2}, new double[0], new double[]{4});
        var sequential = processor.processSequentially(inputs, PartitionStats::calculate);
        var concurrent = processor.processConcurrently(inputs, PartitionStats::calculate, executor);
        for (var results : List.of(sequential, concurrent)) {
            assertEquals(3, results.size());
            assertEquals(0, results.get(0).index());
            assertTrue(results.get(0).isSuccess());
            assertEquals(new PartitionStats(2, 2), results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
            assertEquals(2, results.get(2).index());
            assertEquals(new PartitionStats(4, 4), results.get(2).value());
        }
    }

    @Test
    void rejectsMissingAndNonFiniteData() {
        assertThrows(IllegalArgumentException.class, () -> PartitionStats.calculate(null));
        assertThrows(IllegalArgumentException.class, () -> PartitionStats.calculate(new double[]{Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> PartitionStats.calculate(new double[]{Double.POSITIVE_INFINITY}));
        assertThrows(ArithmeticException.class, () -> PartitionStats.calculate(new double[]{Double.MAX_VALUE, Double.MAX_VALUE}));
    }

    @Test
    void returnsInputOrderEvenWhenSecondTaskFinishesFirst() throws InterruptedException {
        var numbers = new BatchProcessor<Integer, Integer>();
        var thirdStarted = new CountDownLatch(1);
        var results = numbers.processConcurrently(List.of(1, 2, 3), number -> {
            // В пуле два потока. Пока первый ждёт, третий стартует только после второго.
            if (number == 1) {
                thirdStarted.await();
            } else if (number == 3) {
                thirdStarted.countDown();
            }
            return number * 10;
        }, executor);
        assertEquals(10, results.get(0).value());
        assertEquals(20, results.get(1).value());
        assertEquals(30, results.get(2).value());
    }

    @Test
    void interruptionCancelsUnfinishedTask() throws InterruptedException {
        var caller = Thread.currentThread();
        var cancelled = new CountDownLatch(1);
        var gate = new CountDownLatch(1);
        try {
            assertThrows(InterruptedException.class, () -> processor.processConcurrently(
                    List.of(new double[]{1}), values -> {
                        caller.interrupt();
                        try {
                            gate.await();
                        } catch (InterruptedException error) {
                            cancelled.countDown();
                            throw error;
                        }
                        return PartitionStats.calculate(values);
                    }, executor));
            assertTrue(cancelled.await(5, TimeUnit.SECONDS));
        } finally {
            gate.countDown();
        }
    }

    @Test
    void sequentialInterruptionRestoresFlagAndStopsProcessing() {
        try {
            var failure = assertThrows(IllegalStateException.class, () ->
                    processor.processSequentially(List.of(new double[]{1}), values -> {
                        throw new InterruptedException();
                    }));
            assertInstanceOf(InterruptedException.class, failure.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
