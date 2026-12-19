package cn.edu.whut.sept.zuul;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashMap;

public class Room
{
    private String description;
    private HashMap<String, Room> exits;
    private ArrayList<Item> items;

    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    public String getShortDescription()
    {
        return description;
    }

    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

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
     * 获取房间中的物品列表。
     *
     * @return 房间中的物品列表
     */
    public ArrayList<Item> getItems()
    {
        return items;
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

        String result = "Items: ";
        for(Item item : items) {
            result += item.getName() + " ";
        }
        return result;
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


