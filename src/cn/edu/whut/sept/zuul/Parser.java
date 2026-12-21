
package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类负责解析用户输入的游戏命令。
 * 通过 Scanner 读取用户输入，将输入内容拆分为命令单词和参数，
 * 并利用 CommandWords 判断命令是否有效。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser
{
    /** 用于管理和判断游戏中的有效命令。 */
    private CommandWords commands;

    /** 用于读取用户在终端中输入的内容。 */
    private Scanner reader;

    /**
     * 创建命令解析器，并初始化命令管理对象和输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从终端读取用户输入，并将其解析为游戏命令。
     * 输入内容最多拆分为命令单词和一个参数，
     * 然后判断命令单词是否有效。
     *
     * @return 根据用户输入创建的 Command 对象
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 显示游戏中所有有效的命令。
     * 具体显示工作由 CommandWords 类完成。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
