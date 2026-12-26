package cn.edu.whut.sept.zuul;

/**
 * 处理 back 命令，使玩家返回上一个房间。
 */
public class BackHandler implements CommandHandler {

    /**
     * 执行返回上一个房间的操作。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        game.backRoom();
        return false;
    }

    /**
     * 创建 BackHandler 对象。
     */
    public BackHandler() {
    }
}
