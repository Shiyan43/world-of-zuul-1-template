package cn.edu.whut.sept.zuul;

/**
 * 处理 eat 命令，让玩家吃掉可食用的物品。
 *
 * @version 1.0
 */
public class EatHandler implements CommandHandler {

    @Override
    public boolean execute(Game game, Command command) {
        game.eatItem(command.getSecondWord());
        return false;
    }

    /**
     * 创建 EatHandler 对象。
     */
    public EatHandler() {
    }
}