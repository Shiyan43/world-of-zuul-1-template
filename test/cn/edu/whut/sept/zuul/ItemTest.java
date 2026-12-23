package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    @Test
    void createValidItem() {
        Item item = new Item("map", "A map of the university.", 0.1);

        assertEquals("map", item.getName());
        assertEquals("A map of the university.", item.getDescription());
        assertEquals(0.1, item.getWeight(), 0.0001);
    }

    @Test
    void rejectEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("", "A map.", 0.1);
        });
    }

    @Test
    void rejectNullDescription() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("map", null, 0.1);
        });
    }

    @Test
    void rejectNegativeWeight() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("map", "A map.", -0.1);
        });
    }

    @Test
    void rejectInvalidWeight() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("map", "A map.", Double.NaN);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Item("map", "A map.", Double.POSITIVE_INFINITY);
        });
    }
}