package cn.edu.whut.sept.zuul;

/**
 * 处理 use 命令，使用玩家背包中的物品。
 */
public class UseHandler implements CommandHandler {

    /**
     * 执行物品使用操作。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Use what?");
        } else {
            game.useItem(command.getSecondWord());
        }

        return false;
    }

    /**
     * 创建 UseHandler 对象。
     */
    public UseHandler() {
    }
}