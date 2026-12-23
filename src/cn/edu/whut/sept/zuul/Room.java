
package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏中的一个房间。
 * 房间包含描述信息、出口和可以拾取的物品。
 */
public class Room
{
    /** 房间的描述信息。 */
    private String description;

    /** 房间出口集合，保存方向和对应的相邻房间。 */
    private HashMap<String, Room> exits;

    /** 当前房间中的物品列表。 */
    private ArrayList<Item> items;

    /**
     * 创建一个房间。
     *
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 设置房间的出口。
     *
     * @param direction 出口方向
     * @param neighbor 相邻的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包括出口信息。
     *
     * @return 房间完整描述
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 获取房间所有出口的描述。
     *
     * @return 出口方向字符串
     */
    private String getExitString()
    {
        StringBuilder result = new StringBuilder("Exits:");

        for(String exit : exits.keySet()) {
            result.append(" ").append(exit);
        }

        return result.toString();
    }

    /**
     * 根据方向获取相邻房间。
     *
     * @param direction 出口方向
     * @return 相邻房间，如果没有该出口则返回null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向房间中添加物品。
     *
     * @param item 要添加的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 获取房间中的物品列表副本。
     *
     * @return 房间物品列表的副本
     */
    public ArrayList<Item> getItems()
    {
        return new ArrayList<>(items);
    }

    /**
     * 获取房间物品的描述信息。
     *
     * @return 房间中的物品描述
     */
    public String getItemDescription()
    {
        if(items.isEmpty()) {
            return "Items: none";
        }

        StringBuilder result = new StringBuilder("Items: ");

        for(Item item : items) {
            result.append(item.getName()).append(" ");
        }

        return result.toString();
    }

    /**
     * 根据名称查找房间中的物品。
     *
     * @param name 物品名称
     * @return 找到的物品，未找到则返回null
     */
    public Item getItem(String name)
    {
        for(Item item : items) {
            if(item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }

        return null;
    }

    /**
     * 从房间中移除指定物品。
     *
     * @param item 要移除的物品
     */
    public void removeItem(Item item)
    {
        items.remove(item);
    }
}
