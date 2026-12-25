
package cn.edu.whut.sept.zuul;

/**
 * 该类负责管理游戏中所有有效的命令单词。
 * 提供判断命令是否有效以及显示全部有效命令的功能。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords
{
    /** 游戏中允许用户输入的所有有效命令。 */
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "back",
            "take", "inventory", "drop", "examine", "use","eat","items"
    };

    /**
     * 创建命令单词管理对象。
     * 当前不需要执行额外的初始化操作。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断指定字符串是否为有效的游戏命令。
     *
     * @param aString 待检查的命令字符串
     * @return 如果该字符串是有效命令，则返回 true；否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(String command : validCommands) {
            if(command.equals(aString)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 在终端中显示游戏支持的所有有效命令。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
