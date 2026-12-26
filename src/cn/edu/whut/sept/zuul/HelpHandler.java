package cn.edu.whut.sept.zuul;

/**
 * 处理 help 命令，显示游戏帮助信息。
 */
public class HelpHandler implements CommandHandler {

    /**
     * 显示帮助信息和所有可用命令。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        game.printHelp();
        return false;
    }

    /**
     * 创建 HelpHandler 对象。
     */
    public HelpHandler() {
    }
}