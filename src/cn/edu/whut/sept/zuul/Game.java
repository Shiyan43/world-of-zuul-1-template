
package cn.edu.whut.sept.zuul;

import java.util.Stack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
/**
 * 该类是 World of Zuul 游戏的主控制类。
 * <p>
 * World of Zuul 是一款简单的文本冒险游戏，玩家可以在由多个房间组成的迷宫中探险。
 * Game 类负责创建和初始化游戏中的房间、解析器以及玩家背包，
 * 并控制游戏的运行过程。
 * </p>
 *
 * <p>启动游戏时，需要创建 Game 类的实例并调用 play() 方法。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 用于读取和解析用户输入的命令。 */
    private Parser parser;

    /** 管理玩家的位置、背包和负重。 */
    private Player player;

    /** 游戏中的特殊传送房间。 */
    private Room teleporterRoom;

    /** 可供随机传送的普通房间列表。 */
    private ArrayList<Room> teleportDestinations;

    /** 用于保存玩家之前访问过的房间，以便执行返回操作。 */
    private Stack<Room> roomHistory;

    /**
     * 保存命令名称与对应命令处理器之间的映射关系。
     */
    private Map<String, CommandHandler> commandHandlers;
    /** 用于随机选择传送目的地。 */
    private Random random;

    /**
     * 获取玩家当前所在的房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom() {
        return player.getCurrentRoom();
    }

    /**
     * 获取玩家背包中的物品。
     *
     * @return 背包物品列表的副本
     */
    public ArrayList<Item> getInventory() {
        return new ArrayList<>(player.getInventory());
    }

    /**
     * 获取玩家当前负重。
     *
     * @return 当前负重
     */
    public double getCurrentWeight() {
        return player.getCurrentWeight();
    }

    /**
     * 获取玩家最大负重。
     *
     * @return 最大负重
     */
    public double getMaxWeight() {
        return player.getMaxWeight();
    }

    /**
     * 执行指定游戏命令，供图形界面调用。
     *
     * @param commandWord 命令名称
     * @param secondWord 命令参数
     * @return 是否请求退出游戏
     */
    public boolean executeCommand(String commandWord, String secondWord) {
        Command command = new Command(commandWord, secondWord);
        return processCommand(command);
    }
    /**
     * 创建游戏并初始化内部数据和解析器。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
        roomHistory = new Stack<>();
        commandHandlers = new HashMap<>();
        random = new Random();
        registerCommandHandlers();
    }

    /**
     * 注册所有游戏命令及其对应的处理器。
     */
    private void registerCommandHandlers() {
        commandHandlers.put("go", new GoHandler());
        commandHandlers.put("quit", new QuitHandler());
        commandHandlers.put("help", new HelpHandler());
        commandHandlers.put("look", new LookHandler());
        commandHandlers.put("back", new BackHandler());
        commandHandlers.put("take", new TakeHandler());
        commandHandlers.put("inventory", new InventoryHandler());
        commandHandlers.put("drop", new DropHandler());
        commandHandlers.put("examine", new ExamineHandler());
        commandHandlers.put("use", new UseHandler());
        commandHandlers.put("items", new ItemsHandler());
        commandHandlers.put("eat", new EatHandler());
    }

    /**
     * 创建所有房间对象，并设置房间之间的出口，
     * 同时为各个房间添加初始物品。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        outside.addItem(new Item(
                "cookie",
                "A magical cookie that increases your maximum carrying weight.",
                0.1
        ));
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 设置随机传送的目的地，不包括传送房间本身。
        teleportDestinations = new ArrayList<>();
        teleportDestinations.add(outside);
        teleportDestinations.add(theater);
        teleportDestinations.add(pub);
        teleportDestinations.add(lab);
        teleportDestinations.add(office);
        teleporterRoom = new Room("in a mysterious teleporter room");
        // create items
        outside.addItem(new Item("map", "A map of the university.", 0.1));
        theater.addItem(new Item("book", "A book about computer science.", 0.5));
        pub.addItem(new Item("bottle", "An empty glass bottle.", 0.3));
        lab.addItem(new Item("key", "A small key for the laboratory.", 0.2));
        office.addItem(new Item("notebook", "A notebook with some notes.", 0.4));

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        // 设置传送房间的入口
        outside.setExit("north", teleporterRoom);
        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        player = new Player(outside, 1.0);  // 玩家初始负重上限为 2.0
    }

    /**
     * 启动游戏并执行主循环。
     * 游戏会持续读取和执行用户输入的命令，
     * 直到用户输入退出命令。
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.
        // Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出游戏欢迎信息和初始房间描述。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 根据命令名称查找对应的处理器，并执行命令。
     *
     * @param command 用户输入的命令
     * @return 如果命令要求退出游戏则返回 true，否则返回 false
     */
    private boolean processCommand(Command command) {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        CommandHandler handler = commandHandlers.get(commandWord);

        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        return handler.execute(this, command);
    }

    /**
     * 执行 help 命令，在终端输出游戏帮助信息，
     * 包括游戏的简单介绍和可使用的命令列表。
     */
    void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 go 命令，根据指定方向进入相邻房间。
     * 如果当前房间不存在对应方向的出口，则输出错误提示。
     *
     * @param command 用户输入的移动命令
     */
    void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.push(player.getCurrentRoom());
            player.setCurrentRoom(nextRoom);

            // 如果进入特殊传送房间，则随机传送到一个普通房间。
            if (player.getCurrentRoom() == teleporterRoom) {
                player.setCurrentRoom(teleportDestinations.get(
                        random.nextInt(teleportDestinations.size())
                ));
                System.out.println("A mysterious force transports you!");
            }

            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 返回玩家上一次访问的房间。
     * 如果没有历史房间记录，则输出无法返回的提示。
     */
    /**
     * 返回玩家上一次访问的房间。
     * 如果没有历史房间记录，则输出无法返回的提示。
     */
    void backRoom()
    {
        if(roomHistory.empty()) {
            System.out.println("You cannot go back!");
        }
        else {
            player.setCurrentRoom(roomHistory.pop());
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }


    /**
     * 从当前房间拾取指定物品，并将其放入玩家背包。
     * 如果物品不存在或超过背包负重上限，则拒绝拾取。
     *
     * @param itemName 要拾取的物品名称
     */
    void takeItem(String itemName)
    {
        Item item = player.getCurrentRoom().getItem(itemName);

        if (item == null) {
            System.out.println("There is no such item here!");
            return;
        }

        if (!player.takeItem(item)) {
            System.out.println("Your inventory is too heavy! Maximum weight: "
                    + player.getMaxWeight());
            return;
        }

        player.getCurrentRoom().removeItem(item);
        System.out.println("You picked up: " + item.getName());
        System.out.println("Current weight: " + player.getCurrentWeight()
                + "/" + player.getMaxWeight());
    }


    private Item findInventoryItem(String itemName)
    {
        return player.findItem(itemName);
    }


    /**
     * 将玩家背包中的指定物品丢弃到当前房间。
     *
     * @param itemName 要丢弃的物品名称
     */

    /**
     * 将指定物品或全部物品从背包放回当前房间。
     *
     * @param itemName 物品名称，输入 all 表示丢弃全部物品
     */
    void dropItem(String itemName) {

        // 输入 all 时，丢弃背包中的全部物品
        if ("all".equalsIgnoreCase(itemName)) {

            ArrayList<Item> inventory = player.getInventory();

            if (inventory.isEmpty()) {
                System.out.println("Your inventory is empty!");
                return;
            }

            for (Item item : inventory) {
                player.dropItem(item);
                player.getCurrentRoom().addItem(item);
                System.out.println("You dropped: " + item.getName());
            }

            System.out.println("All items have been dropped.");
            System.out.println("Current weight: "
                    + player.getCurrentWeight()
                    + "/" + player.getMaxWeight());

            return;
        }

        // 原有的指定物品丢弃功能
        Item item = player.findItem(itemName);

        if (item == null) {
            System.out.println("You do not have this item!");
            return;
        }

        player.dropItem(item);
        player.getCurrentRoom().addItem(item);

        System.out.println("You dropped: " + item.getName());
        System.out.println("Current weight: "
                + player.getCurrentWeight()
                + "/" + player.getMaxWeight());
    }




    /**
     * 显示玩家背包中的所有物品以及当前负重。
     */
    void showInventory()
    {
        ArrayList<Item> inventory = player.getInventory();

        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty.");
        }
        else {
            System.out.println("Your inventory:");

            for (Item item : inventory) {
                System.out.println("- " + item.getName()
                        + ": " + item.getDescription()
                        + " (Weight: " + item.getWeight() + ")");
            }
        }

        System.out.println("Total weight: " + player.getCurrentWeight()
                + "/" + player.getMaxWeight());
    }


    /**
     * 查看指定物品的详细信息。
     * 可以查看当前房间或玩家背包中的物品。
     *
     * @param itemName 要查看的物品名称
     */
    void examineItem(String itemName)
    {
        Item item = player.getCurrentRoom().getItem(itemName);

        // 如果当前房间没有该物品，则在玩家背包中查找
        if (item == null) {
            item = player.findItem(itemName);
        }

        if (item == null) {
            System.out.println("You cannot find that item!");
        }
        else {
            System.out.println("Item: " + item.getName());
            System.out.println("Description: " + item.getDescription());
            System.out.println("Weight: " + item.getWeight());
        }
    }

    /**
     * 使用玩家背包中的指定物品。
     *
     * @param itemName 要使用的物品名称
     */
    void useItem(String itemName)
    {
        Item item = findInventoryItem(itemName);

        // 如果背包中不存在该物品
        if(item == null) {
            System.out.println("You do not have this item!");
            return;
        }

        // 根据物品名称执行不同的使用效果
        if(item.getName().equalsIgnoreCase("map")) {
            System.out.println("You look at the map and learn about the university.");
        }
        else if(item.getName().equalsIgnoreCase("book")) {
            System.out.println("You read the book about computer science.");
        }
        else if(item.getName().equalsIgnoreCase("bottle")) {
            System.out.println("You look inside the empty bottle.");
        }
        else if(item.getName().equalsIgnoreCase("key")) {
            System.out.println("You hold the key. It may unlock something.");
        }
        else if(item.getName().equalsIgnoreCase("notebook")) {
            System.out.println("You read the notes in the notebook.");
        }
        else {
            System.out.println("You cannot use this item.");
        }
    }

    /**
     * 吃掉魔法饼干，增加玩家的最大负重。
     *
     * @param itemName 要吃的物品名称
     */
    void eatItem(String itemName) {
        if (itemName == null) {
            System.out.println("Eat what?");
            return;
        }

        if (!itemName.equalsIgnoreCase("cookie")) {
            System.out.println("You cannot eat this item.");
            return;
        }

        Item cookie = player.findItem(itemName);

        if (cookie == null) {
            System.out.println("You do not have a cookie to eat!");
            return;
        }

        // 吃掉饼干，从背包中移除
        player.dropItem(cookie);

        // 最大负重增加 1.0
        player.increaseMaxWeight(1.0);

        System.out.println("You ate the magic cookie!");
        System.out.println("Maximum weight increased to "
                + player.getMaxWeight() + ".");
    }
}
