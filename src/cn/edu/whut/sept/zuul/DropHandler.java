package cn.edu.whut.sept.zuul;

/**
 * 处理 drop 命令，将背包中的物品放回当前房间。
 */
public class DropHandler implements CommandHandler {

    /**
     * 执行丢弃物品操作。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
        } else {
            game.dropItem(command.getSecondWord());
        }

        return false;
    }

    /**
     * 创建 DropHandler 对象。
     */
    public DropHandler() {
    }
}