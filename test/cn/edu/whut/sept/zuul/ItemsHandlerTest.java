
package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ItemsHandlerTest {

    @Test
    void showItemsInCurrentRoom() {
        Game game = new Game();
        ItemsHandler handler = new ItemsHandler();
        Command command = new Command("items", null);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            boolean shouldQuit = handler.execute(game, command);

            assertFalse(shouldQuit);
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString();

        assertTrue(result.contains("Items in this room:"));
        assertTrue(result.contains("cookie"));
        assertTrue(result.contains("map"));
    }
}
