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
}