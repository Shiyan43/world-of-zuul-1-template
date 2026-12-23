
package cn.edu.whut.sept.zuul;

/**
 * 该类用于表示用户输入的一条游戏命令。
 * 每条命令由命令单词和第二个单词（可选参数）组成。
 * 负责保存命令内容，并提供相关的判断和获取方法。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Command
{
    /** 保存用户输入的命令单词。 */
    private String commandWord;

    /** 保存用户输入的第二个单词，可能为空。 */
    private String secondWord;

    /**
     * 创建一条游戏命令。
     *
     * @param firstWord 命令单词，可以为 null，表示未知命令
     * @param secondWord 命令的第二个单词，可以为 null
     */
    public Command(String firstWord, String secondWord)
    {
        if(firstWord != null && firstWord.trim().isEmpty()) {
            throw new IllegalArgumentException("Command word cannot be empty.");
        }

        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令单词。
     *
     * @return 当前命令的命令单词，如果命令无效则返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二个单词。
     *
     * @return 命令的第二个单词，如果不存在则返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断当前命令是否为未知命令。
     *
     * @return 如果命令单词为 null，则返回 true；否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断当前命令是否包含第二个单词。
     *
     * @return 如果第二个单词不为 null，则返回 true；否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
