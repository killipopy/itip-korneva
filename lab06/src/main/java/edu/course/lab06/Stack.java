package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class Stack<T> {
    private final List<T> values = new ArrayList<>();

    public void push(T value) {
        values.add(Objects.requireNonNull(value, "value"));
    }

    public T pop() {
        return values.remove(topIndex());
    }

    public T peek() {
        return values.get(topIndex());
    }

    public int size() {
        return values.size();
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    private int topIndex() {
        if (isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
        return size() - 1;
    }
}
