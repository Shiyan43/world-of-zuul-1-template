package cn.edu.whut.sept.zuul;

/**
 * 处理 go 命令，控制玩家在不同房间之间移动。
 */
public class GoHandler implements CommandHandler {

    /**
     * 执行房间移动操作。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        game.goRoom(command);
        return false;
    }

    /**
     * 创建 GoHandler 对象。
     */
    public GoHandler() {
    }
}