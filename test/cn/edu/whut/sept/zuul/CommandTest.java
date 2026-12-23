package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CommandTest {

    @Test
    void getCommandWord() {
        Command command = new Command("go", "north");
        assertEquals("go", command.getCommandWord());
    }

    @Test
    void getSecondWord() {
        Command command = new Command("go", "north");
        assertEquals("north", command.getSecondWord());
    }

    @Test
    void isUnknown() {
        Command command1 = new Command(null, "north");
        Command command2 = new Command("go", "north");

        assertTrue(command1.isUnknown());
        assertFalse(command2.isUnknown());
    }

    @Test
    void hasSecondWord() {
        Command command1 = new Command("go", "north");
        Command command2 = new Command("look", null);

        assertTrue(command1.hasSecondWord());
        assertFalse(command2.hasSecondWord());
    }

    @Test
    void rejectEmptyCommandWord() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Command("", "north");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Command("   ", "north");
        });
    }
}