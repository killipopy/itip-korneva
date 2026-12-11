package edu.course.lab06;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {
    @Test
    void startsEmptyAndRejectsReadingOrRemovingAnElement() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
    }

    @Test
    void removesStringsInReverseInsertionOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");

        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals(2, stack.size());
        assertEquals("second", stack.pop());
        assertEquals(1, stack.size());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void supportsIntegersAndRejectsNull() {
        Stack<Integer> stack = new Stack<>();
        stack.push(42);

        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals(42, stack.pop());
    }
}
