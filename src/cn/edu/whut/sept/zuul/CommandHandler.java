package cn.edu.whut.sept.zuul;

/**
 * 命令处理器接口。
 * 所有具体命令处理器都需要实现该接口，
 * 从而统一命令执行方式。
 */
public interface CommandHandler {

    /**
     * 执行对应的游戏命令。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return 如果需要结束游戏则返回 true，否则返回 false
     */
    boolean execute(Game game, Command command);
}