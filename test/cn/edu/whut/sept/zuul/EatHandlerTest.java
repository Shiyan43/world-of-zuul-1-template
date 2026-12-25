
package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class EatHandlerTest {

    @Test
    void eatCookieSuccessfully() {
        Game game = new Game();
        EatHandler handler = new EatHandler();
        Command command = new Command("eat", "cookie");

        game.takeItem("cookie");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            boolean shouldQuit = handler.execute(game, command);

            assertFalse(shouldQuit);
        } finally {
            System.setOut(originalOut);
        }

        assertFalse(game.getInventory().stream()
                .anyMatch(item -> item.getName().equalsIgnoreCase("cookie")));

        assertTrue(output.toString().contains(
                "Maximum weight increased to 2.0."));
    }

    @Test
    void cannotEatCookieTwice() {
        Game game = new Game();
        EatHandler handler = new EatHandler();
        Command command = new Command("eat", "cookie");

        game.takeItem("cookie");
        handler.execute(game, command);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            handler.execute(game, command);
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString().contains(
                "You do not have a cookie to eat!"));
    }
}
