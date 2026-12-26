package cn.edu.whut.sept.zuul;

/**
 * 处理 take 命令，从当前房间拾取物品。
 */
public class TakeHandler implements CommandHandler {

    /**
     * 执行拾取物品操作。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
        } else {
            game.takeItem(command.getSecondWord());
        }

        return false;
    }

    /**
     * 创建 TakeHandler 对象。
     */
    public TakeHandler() {
    }
}