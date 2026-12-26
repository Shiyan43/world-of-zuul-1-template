package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    @Test
    void teleportToRandomRoom() {
        Game game = new Game();

        // 从学校入口向北进入随机传送房间。
        game.goRoom(new Command("go", "north"));

        String destination = game.getCurrentRoom().getShortDescription();

        // 确认最终到达五个普通房间之一，而不是停留在传送房间。
        assertNotEquals("in a mysterious teleporter room", destination);

        assertTrue(
                destination.equals("outside the main entrance of the university")
                        || destination.equals("in a lecture theater")
                        || destination.equals("in the campus pub")
                        || destination.equals("in a computing lab")
                        || destination.equals("in the computing admin office")
        );
    }

    @Test
    void backAfterTeleportReturnsToPreviousRoom() {
        Game game = new Game();

        game.goRoom(new Command("go", "north"));
        game.backRoom();

        assertEquals(
                "outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription()
        );
    }

    @Test
    void dropAllItemsReturnsEverythingToRoom() {
        Game game = new Game();

        // 拾取初始房间中的两个物品
        game.takeItem("cookie");
        game.takeItem("map");

        // 确认两个物品都已进入背包
        assertEquals(2, game.getInventory().size());

        // 执行全部丢弃
        game.dropItem("all");

        // 确认背包已经清空
        assertTrue(game.getInventory().isEmpty());
        assertTrue(game.getInventory().isEmpty());

        // 确认两个物品都回到了当前房间
        assertNotNull(game.getCurrentRoom().getItem("cookie"));
        assertNotNull(game.getCurrentRoom().getItem("map"));
    }
}