
package cn.edu.whut.sept.zuul;

/**
 * 处理 inventory 命令，显示玩家背包中的物品。
 */
public class InventoryHandler implements CommandHandler {

    /**
     * 显示玩家当前拥有的物品。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        game.showInventory();
        return false;
    }


    /**
     * 创建 InventoryHandler 对象。
     */
    public InventoryHandler() {
    }
}
