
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
        if(name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }

        if(description == null) {
            throw new IllegalArgumentException("Item description cannot be null.");
        }

        if(weight < 0 || Double.isNaN(weight) || Double.isInfinite(weight)) {
            throw new IllegalArgumentException("Item weight must be a valid non-negative number.");
        }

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
