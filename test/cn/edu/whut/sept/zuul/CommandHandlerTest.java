
package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * 命令处理器单元测试类。
 * 测试物品操作命令和退出命令的执行结果。
 */
public class CommandHandlerTest {

    /**
     * 测试 take 命令能否成功拾取物品。
     */
    @Test
    public void testTakeHandler() {
        Game game = new Game();
        TakeHandler handler = new TakeHandler();
        Command command = new Command("take", "map");

        handler.execute(game, command);

        assertEquals(1, game.getInventory().size());
        assertEquals("map", game.getInventory().get(0).getName());
    }

    /**
     * 测试 drop 命令能否将物品放回当前房间。
     */
    @Test
    public void testDropHandler() {
        Game game = new Game();

        // 先拾取地图
        new TakeHandler().execute(
                game, new Command("take", "map"));

        // 再丢弃地图
        new DropHandler().execute(
                game, new Command("drop", "map"));

        assertTrue(game.getInventory().isEmpty());
        assertNotNull(game.getCurrentRoom().getItem("map"));
    }

    /**
     * 测试 take 命令缺少物品名称时能否正确提示。
     */
    @Test
    public void testTakeHandlerWithoutArgument() {
        Game game = new Game();
        TakeHandler handler = new TakeHandler();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            handler.execute(game, new Command("take", null));

            assertTrue(output.toString().contains("Take what?"));
            assertTrue(game.getInventory().isEmpty());
        } finally {
            System.setOut(originalOut);
        }
    }

    /**
     * 测试 quit 命令能否正确返回结束游戏的标志。
     */
    @Test
    public void testQuitHandler() {
        Game game = new Game();
        QuitHandler handler = new QuitHandler();

        boolean result = handler.execute(
                game, new Command("quit", null));

        assertTrue(result);
    }

    /**
     * 测试 quit 命令带有多余参数时不会退出游戏。
     */
    @Test
    public void testQuitHandlerWithArgument() {
        Game game = new Game();
        QuitHandler handler = new QuitHandler();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            boolean result = handler.execute(
                    game, new Command("quit", "something"));

            assertFalse(result);
            assertTrue(output.toString().contains("Quit what?"));
        } finally {
            System.setOut(originalOut);
        }
    }
}
