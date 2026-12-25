package cn.edu.whut.sept.zuul;

import java.util.ArrayList;

/**
 * 处理 items 命令，显示当前房间中的所有物品。
 *
 * @author
 * @version 1.0
 */
public class ItemsHandler implements CommandHandler {

    @Override
    public boolean execute(Game game, Command command) {
        ArrayList<Item> items = game.getCurrentRoom().getItems();

        if (items.isEmpty()) {
            System.out.println("There are no items in this room.");
        } else {
            System.out.println("Items in this room:");

            for (Item item : items) {
                System.out.println("- " + item.getName()
                        + ": " + item.getDescription()
                        + " (Weight: " + item.getWeight() + ")");
            }
        }

        return false;
    }
}