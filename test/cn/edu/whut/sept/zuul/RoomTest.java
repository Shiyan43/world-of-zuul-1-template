package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RoomTest {

    @Test
    void addAndGetItem() {
        Room room = new Room("Test room");
        Item item = new Item("map", "A map.", 0.1);

        room.addItem(item);

        assertNotNull(room.getItem("map"));
        assertEquals("map", room.getItem("map").getName());
    }

    @Test
    void removeItem() {
        Room room = new Room("Test room");
        Item item = new Item("map", "A map.", 0.1);

        room.addItem(item);
        room.removeItem(item);

        assertNull(room.getItem("map"));
    }

    @Test
    void getItemsReturnsCopy() {
        Room room = new Room("Test room");
        Item item = new Item("map", "A map.", 0.1);

        room.addItem(item);

        room.getItems().clear();

        assertNotNull(room.getItem("map"));
    }

    @Test
    void emptyRoomHasNoItemsDescription() {
        Room room = new Room("Test room");

        assertEquals("Items: none", room.getItemDescription());
    }
}
