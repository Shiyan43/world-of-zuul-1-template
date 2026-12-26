package cn.edu.whut.sept.zuul;

/**
 * 处理 look 命令，显示当前房间的信息。
 */
public class LookHandler implements CommandHandler {

    /**
     * 显示当前房间的描述、出口和物品信息。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        System.out.println(game.getCurrentRoom().getLongDescription());
        System.out.println(game.getCurrentRoom().getItemDescription());
        return false;
    }

    /**
     * 创建 LookHandler 对象。
     */
    public LookHandler() {
    }
}