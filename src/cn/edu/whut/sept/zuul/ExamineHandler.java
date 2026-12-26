package cn.edu.whut.sept.zuul;

/**
 * 处理 examine 命令，查看物品的详细信息。
 */
public class ExamineHandler implements CommandHandler {

    /**
     * 执行物品检查操作。
     *
     * @param game 当前游戏对象
     * @param command 用户输入的命令
     * @return false，表示游戏继续
     */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Examine what?");
        } else {
            game.examineItem(command.getSecondWord());
        }

        return false;
    }

    /**
     * 创建 ExamineHandler 对象。
     */
    public ExamineHandler() {
    }
}