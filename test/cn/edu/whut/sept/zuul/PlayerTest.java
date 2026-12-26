
package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void createPlayer() {
        Room room = new Room("outside the university");
        Player player = new Player(room, 2.0);

        assertEquals(room, player.getCurrentRoom());
        assertEquals(2.0, player.getMaxWeight());
        assertEquals(0.0, player.getCurrentWeight());
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void takeItemWithinWeightLimit() {
        Room room = new Room("laboratory");
        Player player = new Player(room, 2.0);
        Item item = new Item("map", "A university map.", 0.5);

        assertTrue(player.takeItem(item));
        assertEquals(0.5, player.getCurrentWeight());
        assertEquals(1, player.getInventory().size());
    }

    @Test
    void rejectItemExceedingWeightLimit() {
        Room room = new Room("laboratory");
        Player player = new Player(room, 1.0);

        Item map = new Item("map", "A university map.", 0.1);
        Item book = new Item("book", "A computer science book.", 0.5);
        Item key = new Item("key", "A small key.", 0.2);
        Item notebook = new Item("notebook", "A notebook.", 0.4);

        assertTrue(player.takeItem(map));
        assertTrue(player.takeItem(book));
        assertTrue(player.takeItem(key));

        assertFalse(player.takeItem(notebook));

        assertEquals(0.8, player.getCurrentWeight(), 0.0001);
        assertEquals(3, player.getInventory().size());
    }

    @Test
    void droppingItemReducesCurrentWeight() {
        Room room = new Room("laboratory");
        Player player = new Player(room, 2.0);
        Item item = new Item("map", "A university map.", 0.5);

        assertTrue(player.takeItem(item));
        assertEquals(0.5, player.getCurrentWeight());

        assertTrue(player.dropItem(item));
        assertEquals(0.0, player.getCurrentWeight());
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void rejectTakingDuplicateItem() {
        Room room = new Room("laboratory");
        Player player = new Player(room, 2.0);
        Item item = new Item("map", "A university map.", 0.5);

        assertTrue(player.takeItem(item));
        assertFalse(player.takeItem(item));

        assertEquals(0.5, player.getCurrentWeight());
        assertEquals(1, player.getInventory().size());
    }

    @Test
    void increaseMaxWeight() {
        Room room = new Room("laboratory");
        Player player = new Player(room, 1.0);

        player.increaseMaxWeight(1.0);

        assertEquals(2.0, player.getMaxWeight());
    }

    @Test
    void rejectInvalidWeightIncrease() {
        Room room = new Room("laboratory");
        Player player = new Player(room, 1.0);

        assertThrows(IllegalArgumentException.class,
                () -> player.increaseMaxWeight(0));

        assertThrows(IllegalArgumentException.class,
                () -> player.increaseMaxWeight(-1));
    }

    @Test
    void createPlayerWithName() {
        Room room = new Room("outside the university");
        Player player = new Player("Alice", room, 2.0);

        assertEquals("Alice", player.getName());
        assertEquals(room, player.getCurrentRoom());
        assertEquals(2.0, player.getMaxWeight());
    }
}
