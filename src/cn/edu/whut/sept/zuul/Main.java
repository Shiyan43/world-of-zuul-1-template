
package cn.edu.whut.sept.zuul;

/**
 * World of Zuul 游戏的程序入口类。
 * 负责创建 Game 对象并启动游戏。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Main {

    /**
     * 程序主方法，创建游戏实例并启动游戏。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }

    /**
     * 创建 Main 对象。
     */
    public Main() {
    }
}
