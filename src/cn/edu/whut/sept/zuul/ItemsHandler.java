
package cn.edu.whut.sept.zuul;

import java.util.ArrayList;

/**
 * 处理 items 命令，同时显示当前房间和玩家背包中的物品。
 *
 * @version 1.0
 */
public class ItemsHandler implements CommandHandler {

    @Override
    public boolean execute(Game game, Command command) {

        // 获取当前房间中的物品
        ArrayList<Item> roomItems = game.getCurrentRoom().getItems();

        // 获取玩家背包中的物品
        ArrayList<Item> inventory = game.getInventory();

        // 显示房间物品
        System.out.println("========== Items in this room ==========");

        double roomTotalWeight = 0.0;

        if (roomItems.isEmpty()) {
            System.out.println("There are no items in this room.");
        } else {
            for (Item item : roomItems) {
                System.out.println("- " + item.getName()
                        + ": " + item.getDescription()
                        + " (Weight: " + item.getWeight() + ")");

                roomTotalWeight += item.getWeight();
            }
        }

        System.out.println("Room total weight: " + roomTotalWeight);

        // 显示玩家背包物品
        System.out.println();
        System.out.println("========== Your inventory ==========");

        double inventoryTotalWeight = 0.0;

        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            for (Item item : inventory) {
                System.out.println("- " + item.getName()
                        + ": " + item.getDescription()
                        + " (Weight: " + item.getWeight() + ")");

                inventoryTotalWeight += item.getWeight();
            }
        }

        System.out.println("Inventory total weight: "
                + inventoryTotalWeight);

        return false;
    }

    /**
     * 创建 ItemsHandler 对象。
     */
    public ItemsHandler() {
    }
}
