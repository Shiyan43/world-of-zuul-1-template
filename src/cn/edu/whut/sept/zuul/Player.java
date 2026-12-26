
package cn.edu.whut.sept.zuul;

import java.util.ArrayList;

/**
 * 表示游戏中的玩家。
 * 负责管理玩家姓名、当前所在的房间、背包物品以及背包负重。
 *
 * @version 1.0
 */
public class Player {

    /** 玩家姓名。 */
    private String name;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 玩家背包中的物品。 */
    private ArrayList<Item> inventory;

    /** 玩家背包允许承受的最大重量。 */
    private double maxWeight;

    /**
     * 创建默认名称的玩家。
     *
     * @param startRoom 玩家初始所在房间
     * @param maxWeight 背包最大负重
     */
    public Player(Room startRoom, double maxWeight) {
        this("Player", startRoom, maxWeight);
    }

    /**
     * 创建指定名称的玩家。
     *
     * @param name 玩家姓名
     * @param startRoom 玩家初始所在房间
     * @param maxWeight 背包最大负重
     */
    public Player(String name, Room startRoom, double maxWeight) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        if (startRoom == null) {
            throw new IllegalArgumentException("Start room cannot be null.");
        }
        if (!Double.isFinite(maxWeight) || maxWeight < 0) {
            throw new IllegalArgumentException(
                    "Maximum weight must be finite and non-negative.");
        }

        this.name = name.trim();
        this.currentRoom = startRoom;
        this.maxWeight = maxWeight;
        this.inventory = new ArrayList<>();
    }

    /**
     * 获取玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在房间。
     *
     * @param room 新房间
     */
    public void setCurrentRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null.");
        }
        this.currentRoom = room;
    }

    /**
     * 获取背包物品列表副本。
     *
     * @return 背包物品列表
     */
    public ArrayList<Item> getInventory() {
        return new ArrayList<>(inventory);
    }

    /**
     * 计算当前背包总重量。
     *
     * @return 背包总重量
     */
    public double getCurrentWeight() {
        double totalWeight = 0;
        for (Item item : inventory) {
            totalWeight += item.getWeight();
        }
        return totalWeight;
    }

    /**
     * 获取背包最大负重。
     *
     * @return 最大负重
     */
    public double getMaxWeight() {
        return maxWeight;
    }

    /**
     * 增加玩家的最大负重。
     *
     * @param additionalWeight 增加的负重量
     */
    public void increaseMaxWeight(double additionalWeight) {
        if (!Double.isFinite(additionalWeight) || additionalWeight <= 0) {
            throw new IllegalArgumentException(
                    "Additional weight must be finite and positive.");
        }

        maxWeight += additionalWeight;
    }

    /**
     * 尝试将物品放入背包。
     *
     * @param item 要拾取的物品
     * @return 拾取成功返回 true，否则返回 false
     */
    public boolean takeItem(Item item) {
        if (item == null || inventory.contains(item)) {
            return false;
        }

        if (getCurrentWeight() + item.getWeight() > maxWeight) {
            return false;
        }

        inventory.add(item);
        return true;
    }

    /**
     * 从背包中移除物品。
     *
     * @param item 要移除的物品
     * @return 移除成功返回 true，否则返回 false
     */
    public boolean dropItem(Item item) {
        return inventory.remove(item);
    }

    /**
     * 根据名称查找背包物品。
     *
     * @param itemName 物品名称
     * @return 找到的物品，未找到则返回 null
     */
    public Item findItem(String itemName) {
        if (itemName == null) {
            return null;
        }

        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }
}
