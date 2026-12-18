package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        for (T input : inputs) {
            int index = results.size();
            try {
                results.add(TaskResult.success(index, function.apply(input)));
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Sequential processing interrupted", error);
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Callable<R>> tasks = new ArrayList<>();
        for (T input : inputs) {
            tasks.add(() -> function.apply(input));
        }

        // invokeAll сохраняет порядок задач и отменяет незавершённые при прерывании ожидания.
        List<Future<R>> futures = executor.invokeAll(tasks);
        List<TaskResult<R>> results = new ArrayList<>();
        for (Future<R> future : futures) {
            int index = results.size();
            try {
                results.add(TaskResult.success(index, future.get()));
            } catch (ExecutionException error) {
                if (error.getCause() instanceof Exception cause) {
                    results.add(TaskResult.failure(index, cause));
                } else {
                    throw new IllegalStateException("Task failed", error.getCause());
                }
            }
        }
        return results;
    }
}
