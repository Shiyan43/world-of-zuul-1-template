
package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中的一个物品。
 */
public class Item
{
    /** 物品名称。 */
    private String name;

    /** 物品描述。 */
    private String description;

    /** 物品重量。 */
    private double weight;

    /**
     * 创建一个物品。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量
     */
    public Item(String name, String description, double weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     *
     * @return 物品重量
     */
    public double getWeight()
    {
        return weight;
    }
}
