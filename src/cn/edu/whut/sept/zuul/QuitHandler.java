package cn.edu.whut.sept.zuul;

/**
 * 处理 quit 命令，结束游戏。
 */
public class QuitHandler implements CommandHandler {

    /**
     * 判断玩家是否确认退出游戏。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return 没有附加参数时返回 true，表示结束游戏；
     *         否则返回 false，表示继续游戏
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }

    /**
     * 创建 QuitHandler 对象。
     */
    public QuitHandler() {
    }
}