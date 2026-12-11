package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {
    @Test
    void storesAndUpdatesString() {
        Box<String> box = new Box<>("camera-1");
        assertEquals("camera-1", box.get());

        box.set("camera-2");
        assertEquals("camera-2", box.get());

        // box.set(42); // Не компилируется: Box<String> принимает только String.
    }

    @Test
    void storesAndUpdatesInteger() {
        Box<Integer> box = new Box<>(128);
        assertEquals(128, box.get());

        box.set(256);
        assertEquals(256, box.get());
    }
}
