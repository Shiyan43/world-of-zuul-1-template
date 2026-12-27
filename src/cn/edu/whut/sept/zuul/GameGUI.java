package cn.edu.whut.sept.zuul;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GameGUI {

    private final Game game;

    private JFrame frame;
    private JLabel roomLabel;
    private JLabel weightLabel;
    private JLabel itemInfoLabel;

    private DefaultListModel<String> roomItemModel;
    private DefaultListModel<String> inventoryModel;

    private JList<String> roomItemList;
    private JList<String> inventoryList;

    private JTextArea outputArea;
    private JTextField commandField;

    private Map<String, JButton> directionButtons;

    public GameGUI() {
        game = new Game();

        initializeGUI();
        refreshGUI();

        appendOutput("Welcome to World of Zuul!");
        appendOutput(game.getCurrentRoom().getLongDescription());

        frame.setVisible(true);
    }

    /**
     * 初始化游戏图形界面。
     */
    private void initializeGUI() {

        frame = new JFrame("World of Zuul - 图形化游戏");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(1100, 750);
        frame.setMinimumSize(new Dimension(900, 650));
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                exitGame();
            }
        });

        // ================= 顶部区域 =================

        JPanel topPanel = new JPanel(new BorderLayout());

        roomLabel = new JLabel("", SwingConstants.CENTER);
        roomLabel.setFont(new Font("微软雅黑", Font.BOLD, 21));
        roomLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        topPanel.add(roomLabel, BorderLayout.CENTER);

        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton helpButton = new JButton("游戏帮助");
        JButton restartButton = new JButton("重新开始");
        JButton quitButton = new JButton("退出游戏");

        helpButton.addActionListener(e -> showHelp());

        restartButton.addActionListener(e -> restartGame());

        quitButton.addActionListener(e -> exitGame());

        topButtonPanel.add(helpButton);
        topButtonPanel.add(restartButton);
        topButtonPanel.add(quitButton);

        topPanel.add(topButtonPanel, BorderLayout.EAST);

        frame.add(topPanel, BorderLayout.NORTH);

        // ================= 左侧：房间物品 =================

        roomItemModel = new DefaultListModel<>();
        roomItemList = new JList<>(roomItemModel);

        roomItemList.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        roomItemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel roomPanel = new JPanel(new BorderLayout(5, 5));
        roomPanel.setBorder(
                BorderFactory.createTitledBorder("当前房间物品"));

        roomPanel.add(
                new JScrollPane(roomItemList),
                BorderLayout.CENTER);

        roomItemList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String item = roomItemList.getSelectedValue();

                if (item != null) {
                    inventoryList.clearSelection();
                    showItemDetails(item);
                } else if (inventoryList.getSelectedValue() == null) {
                    showDefaultItemInfo();
                }
            }
        });

        JButton takeButton = new JButton("拾取物品");
        JButton roomExamineButton = new JButton("检查物品");

        takeButton.addActionListener(e -> {
            String item = roomItemList.getSelectedValue();

            if (item != null) {
                runCommand("take", item);
            } else {
                appendOutput("请先选择一个物品。");
            }
        });

        roomExamineButton.addActionListener(e -> {
            String item = roomItemList.getSelectedValue();

            if (item != null) {
                runCommand("examine", item);
            } else {
                appendOutput("请先选择一个物品。");
            }
        });

        JPanel roomButtonPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        roomButtonPanel.add(takeButton);
        roomButtonPanel.add(roomExamineButton);

        roomPanel.add(roomButtonPanel, BorderLayout.SOUTH);

        // ================= 右侧：玩家背包 =================

        inventoryModel = new DefaultListModel<>();
        inventoryList = new JList<>(inventoryModel);

        inventoryList.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        inventoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel inventoryPanel = new JPanel(new BorderLayout(5, 5));
        inventoryPanel.setBorder(
                BorderFactory.createTitledBorder("玩家背包"));

        inventoryPanel.add(
                new JScrollPane(inventoryList),
                BorderLayout.CENTER);

        inventoryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String item = inventoryList.getSelectedValue();

                if (item != null) {
                    roomItemList.clearSelection();
                    showItemDetails(item);
                } else if (roomItemList.getSelectedValue() == null) {
                    showDefaultItemInfo();
                }
            }
        });

        JButton dropButton = new JButton("丢弃物品");
        JButton useButton = new JButton("使用物品");
        JButton inventoryExamineButton = new JButton("检查物品");

        dropButton.addActionListener(e -> {
            String item = inventoryList.getSelectedValue();

            if (item != null) {
                runCommand("drop", item);
            } else {
                appendOutput("请先选择一个物品。");
            }
        });

        useButton.addActionListener(e -> {
            String item = inventoryList.getSelectedValue();

            if (item != null) {
                runCommand("use", item);
            } else {
                appendOutput("请先选择一个物品。");
            }
        });

        inventoryExamineButton.addActionListener(e -> {
            String item = inventoryList.getSelectedValue();

            if (item != null) {
                runCommand("examine", item);
            } else {
                appendOutput("请先选择一个物品。");
            }
        });

        JPanel inventoryButtonPanel = new JPanel(
                new GridLayout(1, 3, 5, 5));

        inventoryButtonPanel.add(dropButton);
        inventoryButtonPanel.add(useButton);
        inventoryButtonPanel.add(inventoryExamineButton);

        inventoryPanel.add(
                inventoryButtonPanel,
                BorderLayout.SOUTH);

        // ================= 中间：物品区域 =================

        JPanel itemPanel = new JPanel(
                new GridLayout(1, 2, 10, 10));

        itemPanel.add(roomPanel);
        itemPanel.add(inventoryPanel);

        frame.add(itemPanel, BorderLayout.CENTER);

        // ================= 右侧：游戏消息 =================

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        outputArea.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setPreferredSize(new Dimension(300, 400));
        outputScroll.setBorder(
                BorderFactory.createTitledBorder("游戏消息"));

        frame.add(outputScroll, BorderLayout.EAST);

        // ================= 底部区域 =================

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 8));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 8, 8, 8));

        // 物品详情和负重信息
        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        itemInfoLabel = new JLabel("选择物品可查看详情");
        itemInfoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        weightLabel = new JLabel();
        weightLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        statusPanel.add(itemInfoLabel);
        statusPanel.add(weightLabel);

        bottomPanel.add(statusPanel, BorderLayout.NORTH);

        // 方向按钮
        JPanel directionPanel = new JPanel(new FlowLayout());

        directionButtons = new HashMap<>();

        addDirectionButton(directionPanel, "北", "north");
        addDirectionButton(directionPanel, "南", "south");
        addDirectionButton(directionPanel, "东", "east");
        addDirectionButton(directionPanel, "西", "west");

        JButton backButton = new JButton("返回");

        backButton.addActionListener(e ->
                runCommand("back", null));

        directionPanel.add(backButton);

        bottomPanel.add(directionPanel, BorderLayout.CENTER);

        // 命令输入区域
        JPanel commandPanel = new JPanel(new BorderLayout(5, 5));

        commandField = new JTextField();
        commandField.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JButton executeButton = new JButton("执行命令");

        executeButton.addActionListener(e ->
                executeInputCommand());

        commandField.addActionListener(e ->
                executeInputCommand());

        commandPanel.add(commandField, BorderLayout.CENTER);
        commandPanel.add(executeButton, BorderLayout.EAST);

        bottomPanel.add(commandPanel, BorderLayout.SOUTH);

        frame.add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 添加方向按钮。
     */
    private void addDirectionButton(
            JPanel panel, String text, String direction) {

        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));

        button.addActionListener(e ->
                runCommand("go", direction));

        directionButtons.put(direction, button);

        panel.add(button);
    }

    /**
     * 执行输入框中的命令。
     */
    private void executeInputCommand() {

        String input = commandField.getText().trim();

        if (input.isEmpty()) {
            return;
        }

        String[] parts = input.split("\\s+", 2);

        String commandWord = parts[0];

        String secondWord =
                parts.length > 1 ? parts[1] : null;

        if (commandWord.equalsIgnoreCase("help")) {
            showHelp();
            commandField.setText("");
            return;
        }

        runCommand(commandWord, secondWord);

        commandField.setText("");
    }

    /**
     * 执行游戏命令，并显示命令输出。
     */
    private void runCommand(
            String commandWord, String secondWord) {

        if (commandWord == null || commandWord.trim().isEmpty()) {
            return;
        }

        // 执行退出命令前进行确认
        if (commandWord.equalsIgnoreCase("quit")) {
            int result = JOptionPane.showConfirmDialog(
                    frame,
                    "确定要退出游戏吗？",
                    "退出确认",
                    JOptionPane.YES_NO_OPTION
            );

            if (result != JOptionPane.YES_OPTION) {
                return;
            }
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;
        PrintStream capturedOutput = new PrintStream(output);

        boolean quit = false;

        try {
            System.setOut(capturedOutput);

            quit = game.executeCommand(
                    commandWord, secondWord);

        } catch (Exception ex) {

            appendOutput(
                    "执行命令时发生错误：" + ex.getMessage());

        } finally {
            capturedOutput.flush();
            System.setOut(originalOutput);
            capturedOutput.close();
        }

        String message = output.toString().trim();

        if (!message.isEmpty()) {
            appendOutput(message);
        }

        if (quit) {
            frame.dispose();
            return;
        }

        refreshGUI();
    }

    /**
     * 显示物品详情。
     */
    private void showItemDetails(String itemName) {

        if (itemName == null) {
            showDefaultItemInfo();
            return;
        }

        Item selectedItem =
                game.getCurrentRoom().getItem(itemName);

        if (selectedItem == null) {
            for (Item item : game.getInventory()) {

                if (item.getName().equalsIgnoreCase(itemName)) {
                    selectedItem = item;
                    break;
                }
            }
        }

        if (selectedItem != null) {

            itemInfoLabel.setText(
                    "<html>物品：" + escapeHtml(selectedItem.getName())
                            + "　描述：" + escapeHtml(selectedItem.getDescription())
                            + "　重量：" + selectedItem.getWeight()
                            + "</html>"
            );
        } else {
            showDefaultItemInfo();
        }
    }

    /**
     * 防止物品文本中的特殊字符影响HTML显示。
     */
    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /**
     * 恢复物品详情默认提示。
     */
    private void showDefaultItemInfo() {
        itemInfoLabel.setText("选择物品可查看详情");
    }

    /**
     * 根据当前游戏状态刷新界面。
     */
    private void refreshGUI() {

        Room currentRoom = game.getCurrentRoom();

        // 更新方向按钮状态
        for (String direction : directionButtons.keySet()) {

            JButton button = directionButtons.get(direction);

            boolean hasExit =
                    currentRoom.getExit(direction) != null;

            button.setEnabled(hasExit);
            button.setOpaque(true);
            button.setContentAreaFilled(true);

            if (hasExit) {
                button.setBackground(Color.WHITE);
                button.setForeground(Color.BLACK);
            } else {
                button.setBackground(new Color(190, 190, 190));
                button.setForeground(Color.GRAY);
            }

            button.repaint();
        }

        // 更新房间名称
        roomLabel.setText(
                "当前位置：" + currentRoom.getShortDescription());

        // 更新房间物品列表
        roomItemModel.clear();

        ArrayList<Item> roomItems = currentRoom.getItems();

        for (Item item : roomItems) {
            roomItemModel.addElement(item.getName());
        }

        // 更新玩家背包
        inventoryModel.clear();

        for (Item item : game.getInventory()) {
            inventoryModel.addElement(item.getName());
        }

        // 更新负重
        weightLabel.setText(String.format(
                "当前负重：%.1f / %.1f",
                game.getCurrentWeight(),
                game.getMaxWeight()
        ));

        showDefaultItemInfo();
    }

    /**
     * 显示游戏帮助信息。
     */
    private void showHelp() {

        String helpText =
                "========== World of Zuul 游戏帮助 ==========\n\n"
                        + "【移动命令】\n"
                        + "go north       向北移动\n"
                        + "go south       向南移动\n"
                        + "go east        向东移动\n"
                        + "go west        向西移动\n"
                        + "back           返回上一个房间\n"
                        + "look           查看当前房间\n\n"

                        + "【物品命令】\n"
                        + "items          查看当前房间的物品\n"
                        + "take <物品名>  拾取物品\n"
                        + "drop <物品名>  丢弃物品\n"
                        + "inventory      查看背包\n"
                        + "examine <物品名> 查看物品详情\n"
                        + "use <物品名>   使用物品\n"
                        + "eat <物品名>   食用物品\n\n"

                        + "【其他命令】\n"
                        + "help           查看帮助信息\n"
                        + "quit           退出游戏\n\n"

                        + "【操作提示】\n"
                        + "1. 可以通过方向按钮移动。\n"
                        + "2. 选择房间中的物品后，可以拾取或检查。\n"
                        + "3. 选择背包中的物品后，可以使用、丢弃或检查。\n"
                        + "4. 拾取物品时需要注意背包负重限制。\n"
                        + "5. 使用魔法饼干可以增加背包负重上限。\n\n"
                        + "============================================";

        JTextArea helpArea = new JTextArea(helpText);

        helpArea.setEditable(false);
        helpArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        helpArea.setMargin(new Insets(10, 10, 10, 10));
        helpArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(helpArea);
        scrollPane.setPreferredSize(new Dimension(520, 500));

        JOptionPane.showMessageDialog(
                frame,
                scrollPane,
                "World of Zuul - 游戏帮助",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * 重新开始游戏。
     */
    private void restartGame() {

        int result = JOptionPane.showConfirmDialog(
                frame,
                "重新开始将丢失当前游戏进度，确定继续吗？",
                "重新开始确认",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            frame.dispose();
            SwingUtilities.invokeLater(GameGUI::new);
        }
    }

    /**
     * 退出游戏。
     */
    private void exitGame() {

        int result = JOptionPane.showConfirmDialog(
                frame,
                "确定要退出游戏吗？",
                "退出确认",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            frame.dispose();
        }
    }

    /**
     * 在游戏消息区域显示信息。
     */
    private void appendOutput(String message) {

        outputArea.append(message + "\n\n");

        outputArea.setCaretPosition(
                outputArea.getDocument().getLength());
    }

    /**
     * 图形界面程序入口。
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(GameGUI::new);
    }
}