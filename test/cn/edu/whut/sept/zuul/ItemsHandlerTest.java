
package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ItemsHandlerTest {

    @Test
    void showRoomItemsAndInventory() {
        Game game = new Game();
        ItemsHandler handler = new ItemsHandler();
        Command command = new Command("items", null);

        // 先将 cookie 放入玩家背包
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

        String result = output.toString();

        // 检查房间物品
        assertTrue(result.contains("Items in this room"));
        assertTrue(result.contains("map"));
        assertTrue(result.contains("Room total weight: 0.1"));

        // 检查玩家背包物品
        assertTrue(result.contains("Your inventory"));
        assertTrue(result.contains("cookie"));
        assertTrue(result.contains("Inventory total weight: 0.1"));
    }
}
