package com.mycompany.suzumemap;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;


public class PixelMapGUI extends JFrame {
    
    private int[][] map;
    private ShortestPath.Result shortestPathResult;
    
    private MapPanel mapPanel;
    private JLabel statusLabel;
    private JLabel posLabel;
    private JComboBox<String> pathSelector;
    private JButton showPathsButton;
    private JButton hidePathsButton;
    private JButton startJourneyButton;
    private JButton resetButton;
    private JButton upButton, downButton, leftButton, rightButton;
    private JButton resetPosButton;
    
    private boolean isJourneyActive = false;
    private int currentRow = 0, currentCol = 0;
    private int totalStations = 0;
    private int completedStations = 0;

    private java.util.List<int[]> walkedPath = new ArrayList<>();

    // ===== 悔棋功能：新增字段 =====
    private JButton undoButton;
    // ==============================

    // ===== 存档功能：新增字段 =====
    private JButton saveButton;
    private JButton loadButton;
    // ==============================

    private static final Color COLOR_EMPTY = new Color(230, 230, 230);
    private static final Color COLOR_WALL = new Color(50, 50, 50);
    private static final Color COLOR_STATION = new Color(0, 100, 200);
    private static final Color COLOR_DEST = new Color(200, 0, 0);
    
    private static final Color[] PATH_COLORS = {
        new Color(255, 120, 0, 180),   
        new Color(0, 180, 0, 180),     
        new Color(160, 80, 200, 180),  
        new Color(0, 150, 200, 180)    
    };

    private static final Color COLOR_WALKED_PATH = new Color(255, 200, 0, 150);  // 黄色
    
    public PixelMapGUI() {                                                      // 构造函数，创建窗口、加载地图、初始化UI
        setTitle("Suzume Map - 像素地图 | 自由行走模式");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(null);
        
        loadMapData();
        initUI();

        
        if (map != null) {
            mapPanel.setMap(map);
            statusLabel.setText("地图加载完成 | 大小: " + map.length + "x" + map[0].length);
        }
    }
    
    private void loadMapData() {                                                // 读取4张PNG碎片 → 拼接成完整地图 → 计算最短路径
        try {
            String[] files = {"piece_TL.png", "piece_TR.png", "piece_BL.png", "piece_BR.png"};
            int[][] tl = PixelReader.readImage(files[0]);
            int[][] tr = PixelReader.readImage(files[1]);
            int[][] bl = PixelReader.readImage(files[2]);
            int[][] br = PixelReader.readImage(files[3]);
            
            int[][] bigMap = MapAssembler.mergeMap(tl, tr, bl, br);
            MapAssembler.removeFakeDestinations(bigMap);
            this.map = bigMap;
            this.shortestPathResult = ShortestPath.findAllShortestPaths(map, 4);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载地图失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initUI() {                                                     // 创建界面布局（地图面板 + 顶部控制栏 + 底部状态栏）
        setLayout(new BorderLayout());
        
        mapPanel = new MapPanel();
        JScrollPane scrollPane = new JScrollPane(mapPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
        
        add(createTopPanel(), BorderLayout.NORTH);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createTopPanel() {                                           // 创建顶部控制栏：显示路径、隐藏路径、路径选择、开始旅程、重置旅程
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        panel.setBackground(new Color(240, 240, 240));
        
        showPathsButton = new JButton("🔍 显示最短路径");
        showPathsButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        showPathsButton.setBackground(new Color(100, 150, 200));
        showPathsButton.addActionListener(e -> showShortestPaths());
        panel.add(showPathsButton);
        
        hidePathsButton = new JButton("🙈 隐藏路径");
        hidePathsButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        hidePathsButton.setBackground(new Color(180, 180, 180));
        hidePathsButton.addActionListener(e -> hidePaths());
        hidePathsButton.setEnabled(false);
        panel.add(hidePathsButton);
        
        panel.add(new JLabel("选择路径:"));
        pathSelector = new JComboBox<>();
        pathSelector.setPreferredSize(new Dimension(200, 25));
        pathSelector.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        pathSelector.addActionListener(e -> displaySelectedPath());
        panel.add(pathSelector);
        
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        
        startJourneyButton = new JButton("🚀 开始旅程");
        startJourneyButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        startJourneyButton.setBackground(new Color(100, 200, 100));
        startJourneyButton.addActionListener(e -> startJourney());
        panel.add(startJourneyButton);
        
        resetButton = new JButton("🗺️ 重置旅程");
        resetButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resetButton.addActionListener(e -> resetJourney());
        resetButton.setEnabled(false);
        panel.add(resetButton);
        
        // ===== 悔棋功能：新增按钮 =====
        undoButton = new JButton("↩️ 悔棋");
        undoButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        undoButton.setBackground(new Color(200, 150, 100));
        undoButton.setForeground(Color.WHITE);
        undoButton.addActionListener(e -> undoMove());
        undoButton.setEnabled(false);
        panel.add(undoButton);
        // ==============================

        // ===== 存档功能：新增按钮 =====
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        
        saveButton = new JButton("保存进度");
        saveButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        saveButton.setBackground(new Color(100, 180, 100));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveJourney());
        panel.add(saveButton);
        
        loadButton = new JButton("读取进度");
        loadButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        loadButton.setBackground(new Color(180, 140, 100));
        loadButton.setForeground(Color.WHITE);
        loadButton.addActionListener(e -> loadJourney());
        panel.add(loadButton);
        // ==============================
        
        return panel;
    }
    
    private JPanel createBottomPanel() {                                        // 创建底部面板（状态栏 + 方向键）
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(50, 50, 70));
        mainPanel.setPreferredSize(new Dimension(1200, 110));
        
        JPanel statusPanel = new JPanel(new GridLayout(1, 2));
        statusPanel.setBackground(new Color(50, 50, 70));
        statusPanel.setPreferredSize(new Dimension(1200, 35));
        
        statusLabel = new JLabel("就绪");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        statusPanel.add(statusLabel);
        
        posLabel = new JLabel("");
        posLabel.setForeground(new Color(255, 200, 100));
        posLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        posLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        posLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        statusPanel.add(posLabel);
        
        JPanel directionPanel = createDirectionPanel();
        
        mainPanel.add(statusPanel, BorderLayout.NORTH);
        mainPanel.add(directionPanel, BorderLayout.SOUTH);
        
        return mainPanel;
    }
    
    private JPanel createDirectionPanel() {                                     // 创建方向键面板（上/下/左/右 + 回到起点）
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(60, 60, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 8, 3, 8);
        
        upButton = createDirectionButton("▲", "Up");
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(upButton, gbc);
        
        leftButton = createDirectionButton("◀", "Left");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(leftButton, gbc);
        
        downButton = createDirectionButton("▼", "Down");
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(downButton, gbc);
        
        rightButton = createDirectionButton("▶", "Right");
        gbc.gridx = 2;
        gbc.gridy = 1;
        panel.add(rightButton, gbc);
        
        resetPosButton = new JButton("📍 回到起点");
        resetPosButton.setFont(new Font("微软雅黑", Font.BOLD, 11));
        resetPosButton.setBackground(new Color(200, 150, 50));
        resetPosButton.setForeground(Color.WHITE);
        resetPosButton.setPreferredSize(new Dimension(100, 45));
        resetPosButton.addActionListener(e -> resetPosition());
        gbc.gridx = 3;
        gbc.gridy = 1;
        panel.add(resetPosButton, gbc);
        
        enableDirectionButtons(false);
        
        return panel;
    }
    
    private JButton createDirectionButton(String text, String direction) {      // 创建一个方向按钮（复用代码）
        JButton btn = new JButton(text);
        btn.setFont(new Font("微软雅黑", Font.BOLD, 20));
        btn.setPreferredSize(new Dimension(60, 50));
        btn.setBackground(new Color(100, 150, 200));
        btn.addActionListener(e -> moveDirection(direction));
        return btn;
    }
    
    private void enableDirectionButtons(boolean enabled) {                      // 启用/禁用所有方向按钮（旅程中启用，暂停时禁用）
        upButton.setEnabled(enabled);
        downButton.setEnabled(enabled);
        leftButton.setEnabled(enabled);
        rightButton.setEnabled(enabled);
        resetPosButton.setEnabled(enabled);
    }
    
    private void showShortestPaths() {                                          // 计算并显示所有最短路径（每条路径不同颜色），更新下拉框                                   
        if (shortestPathResult == null || shortestPathResult.paths.isEmpty()) {
            JOptionPane.showMessageDialog(this, "未找到经过4个车站的路径！", "无路径", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        java.util.List<java.util.List<String>> paths = shortestPathResult.paths;
        int steps = shortestPathResult.steps;
        
        pathSelector.removeAllItems();
        for (int i = 0; i < paths.size(); i++) {
            String colorName = switch (i % 4) {
                case 0 -> "橙";
                case 1 -> "绿";
                case 2 -> "紫";
                default -> "蓝";
            };
            pathSelector.addItem("路径 " + (i + 1) + " (" + colorName + ", " + steps + "步)");
        }
        
        if (paths.size() == 1) {
            displaySelectedPath();
        }
        
        showPathsButton.setEnabled(false);
        hidePathsButton.setEnabled(true);
        
        statusLabel.setText("找到 " + paths.size() + " 条最短路径");
    }
    
    private void hidePaths() {                                                  // 隐藏地图上所有路径线
        mapPanel.clearAllPaths();
        showPathsButton.setEnabled(true);
        hidePathsButton.setEnabled(false);
        statusLabel.setText("路径已隐藏");
    }
    
    private void displaySelectedPath() {                                        // 用户选择下拉框中的路径 → 高亮显示该路径
        if (shortestPathResult == null) return;
        
        int index = pathSelector.getSelectedIndex();
        if (index < 0 || index >= shortestPathResult.paths.size()) return;
        
        mapPanel.setAllPathsWithColors(shortestPathResult.paths, index);
        statusLabel.setText("已显示路径 " + (index + 1));
    }
    
    private void startJourney() {                                               // 初始化旅程：重置位置、清空已走路径、启用方向键、隐藏路径 
        if (shortestPathResult == null || shortestPathResult.paths.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先点击「显示最短路径」！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "开始自由旅程！\n\n规则说明：\n" +
            "• 可以随意在迷宫中行走（不能走障碍物）\n" +
            "• 不能重复走同一个格子\n" +
            "• 每到一个蓝色车站需玩 Tic-Tac-Toe 游戏\n" +
            "• 游戏失败会返回起点，已走路径清空\n" +
            "• 到达红色终点即胜利！\n\n" +
            "确定开始吗？",
            "开始旅程", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        isJourneyActive = true;
        currentRow = 0;
        currentCol = 0;
        completedStations = 0;
        walkedPath.clear();
        walkedPath.add(new int[]{0, 0});

        totalStations = 0;
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[0].length; c++) {
                if (map[r][c] == 2) totalStations++;
            }
        }
        
        mapPanel.setWalkedPath(walkedPath);
        mapPanel.setCurrentPosition(currentRow, currentCol);
        mapPanel.clearAllPaths();  
        
        enableDirectionButtons(true);
        startJourneyButton.setEnabled(false);
        resetButton.setEnabled(true);
        undoButton.setEnabled(true);
        showPathsButton.setEnabled(false);
        hidePathsButton.setEnabled(false);
        pathSelector.setEnabled(false);
        
        updateStatus();
        statusLabel.setText("🚶 自由行走！使用方向键移动，不能重复走格子");
    }
    
    private void moveDirection(String direction) {                              // 核心方法：方向键点击时调用 → 检查合法性 → 移动 → 检查是否到车站/终点
        if (!isJourneyActive) {
            statusLabel.setText("请先点击「开始旅程」！");
            return;
        }
        
        int[] delta = getDirectionDelta(direction);
        int newRow = currentRow + delta[0];
        int newCol = currentCol + delta[1];
        
        if (newRow < 0 || newRow >= map.length || newCol < 0 || newCol >= map[0].length) {
            statusLabel.setText("❌ 不能走出边界！");
            return;
        }
        
        if (map[newRow][newCol] == 1) {
            statusLabel.setText("❌ 前方是障碍物，不能通过！");
            return;
        }
        
        if (isVisited(newRow, newCol)) {
            statusLabel.setText("❌ 不能重复走同一个格子！");
            return;
        }
        
        currentRow = newRow;
        currentCol = newCol;
        walkedPath.add(new int[]{currentRow, currentCol});
        
        mapPanel.setWalkedPath(walkedPath);
        mapPanel.setCurrentPosition(currentRow, currentCol);
        updateStatus();
        
        if (map[currentRow][currentCol] == 2) {
            playStationGame();
        }
        else if (map[currentRow][currentCol] == 3) {
            finishJourney(true);
        }
    }
    
    private boolean isVisited(int row, int col) {                               // 检查 (row, col) 是否已经在 walkedPath 中（防止重复走格子）
        for (int[] pos : walkedPath) {
            if (pos[0] == row && pos[1] == col) {
                return true;
            }
        }
        return false;
    }
    
    private void playStationGame() {                                            // 合并点：到达车站 → 弹出TTT选择对话框 → 启动TTTGUIDialog → 根据结果控制旅程
    isJourneyActive = false;
    enableDirectionButtons(false);

    String[] modes = {"Classical", "Reverse", "Order5", "Ultimate"};            // 让玩家选择游戏模式和难度
    
    JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    JComboBox<String> modeCombo = new JComboBox<>(modes);                       // 游戏模式下拉框
    modeCombo.setSelectedIndex(0);
    panel.add(new JLabel("Game Mode:"));
    panel.add(modeCombo);
    
    String[] difficulties = {"Easy", "Medium", "Hard"};                         // 难度下拉框
    JComboBox<String> diffCombo = new JComboBox<>(difficulties);
    diffCombo.setSelectedIndex(1);  
    panel.add(new JLabel("Difficulty:"));
    panel.add(diffCombo);
    
    int choice = JOptionPane.showConfirmDialog(                                 // 弹出选择对话框
        this,
        panel,
        "Select Tic-Tac-Toe Settings",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );
    
    if (choice != JOptionPane.OK_OPTION) {                                      // 用户取消选择
        statusLabel.setText("⏹️ 游戏已取消，继续旅程");
        isJourneyActive = true;
        enableDirectionButtons(true);
        return;
    }
    
    String mode = (String) modeCombo.getSelectedItem();                         // 获取用户选择
    int diff = diffCombo.getSelectedIndex();  
    
    statusLabel.setText("🎮 开始 " + mode + " (" + difficulties[diff] + ")...");

    SwingUtilities.invokeLater(() -> {                                          // 使用 SwingUtilities.invokeLater 确保在GUI线程中执行
        TTTGUIDialog dialog = new TTTGUIDialog(PixelMapGUI.this, mode, diff);   // 这行会阻塞，直到游戏窗口关闭
        boolean playerWon = dialog.getResult();

        if (playerWon) {
            completedStations++;
            statusLabel.setText("✅ 游戏胜利！继续前进 (已完成 " + completedStations + "/" + totalStations + " 个车站)");
            isJourneyActive = true;
            enableDirectionButtons(true);
            updateStatus();
        } else {
            statusLabel.setText("❌ 游戏失败！返回起点重新开始...");
            JOptionPane.showMessageDialog(PixelMapGUI.this, 
                "游戏失败！返回起点重新开始旅程。",
                "失败", JOptionPane.WARNING_MESSAGE);
            resetToStart();
        }
    });
}
    
    private void resetToStart() {                                               // 游戏失败时：清空路径、回到(0,0)、重新开始
        currentRow = 0;
        currentCol = 0;
        completedStations = 0;
        walkedPath.clear();
        walkedPath.add(new int[]{0, 0});
        
        mapPanel.setWalkedPath(walkedPath);
        mapPanel.setCurrentPosition(currentRow, currentCol);
        updateStatus();
        
        isJourneyActive = true;
        enableDirectionButtons(true);
        undoButton.setEnabled(true);
        
        statusLabel.setText("🔄 已返回起点，重新开始旅程");
    }
    
    private void resetPosition() {                                              // 用户点击「回到起点」：清空路径、回到(0,0)
        if (!isJourneyActive) return;
        
        currentRow = 0;
        currentCol = 0;
        completedStations = 0;
        walkedPath.clear();
        walkedPath.add(new int[]{0, 0});
        
        mapPanel.setWalkedPath(walkedPath);
        mapPanel.setCurrentPosition(currentRow, currentCol);
        updateStatus();
        
        isJourneyActive = true;
        enableDirectionButtons(true);
        undoButton.setEnabled(true);
        
        statusLabel.setText("📍 已回到起点，已走路径清空");
    }
    
    private void resetJourney() {                                               // 用户点击「重置旅程」：完全重置所有状态
        if (isJourneyActive) {
            isJourneyActive = false;
            enableDirectionButtons(false);
        }
        
        mapPanel.clearWalkedPath();
        mapPanel.clearCurrentPosition();
        mapPanel.clearAllPaths();
        mapPanel.repaint();
        
        statusLabel.setText("旅程已重置");
        posLabel.setText("");
        startJourneyButton.setEnabled(true);
        resetButton.setEnabled(false);
        undoButton.setEnabled(false);
        showPathsButton.setEnabled(true);
        pathSelector.setEnabled(true);
        
        currentRow = 0;
        currentCol = 0;
        completedStations = 0;
        walkedPath.clear();
    }
    
    private void finishJourney(boolean success) {                               // 到达终点或旅程结束 → 显示胜利/失败消息
        isJourneyActive = false;
        enableDirectionButtons(false);
        startJourneyButton.setEnabled(true);
        resetButton.setEnabled(false);
        undoButton.setEnabled(false);
        showPathsButton.setEnabled(true);
        pathSelector.setEnabled(true);
        
        if (success) {
            statusLabel.setText("🏆 恭喜！成功到达终点！旅程完成！🏆");
            posLabel.setText("🎉 完成！🎉");
            JOptionPane.showMessageDialog(this, "🎉 恭喜！Suzume 成功完成旅程！🎉", "完成", JOptionPane.INFORMATION_MESSAGE);
        } else {
            statusLabel.setText("💀 旅程失败...");
        }
        
        mapPanel.clearWalkedPath();
    }
    
    private void updateStatus() {                                               // 更新底部状态栏：当前位置、步数、车站完成数
        posLabel.setText(String.format("位置: (%d, %d) | 已走: %d步 | 车站: %d/%d",
            currentRow, currentCol, walkedPath.size() - 1, completedStations, totalStations));
    }
    
    /**
     * 悔棋：撤销上一步移动
     * 只能撤销普通移动，不能撤销车站游戏失败和回到起点
     */
    private void undoMove() {                                                   // 撤销上一步移动
        if (!isJourneyActive) {
            statusLabel.setText("⚠️ 旅程未激活，无法悔棋");
            return;
        }
        
        // 检查 walkedPath 是否至少有2步（起点 + 一步移动）
        if (walkedPath.size() <= 1) {
            statusLabel.setText("⚠️ 没有可以撤销的步骤！");
            return;
        }
        
        // 获取上一步位置（倒数第二个）
        int[] prevPos = walkedPath.get(walkedPath.size() - 2);
        currentRow = prevPos[0];
        currentCol = prevPos[1];
        
        // 从 walkedPath 中移除最后一步
        walkedPath.remove(walkedPath.size() - 1);
        
        // 更新界面
        mapPanel.setWalkedPath(walkedPath);
        mapPanel.setCurrentPosition(currentRow, currentCol);
        updateStatus();
        
        statusLabel.setText("↩️ 已撤回一步，回到 (" + currentRow + ", " + currentCol + ")");
    }
    
    // ===== 存档功能：新增方法 =====
    
    private void saveJourney() {
        if (!isJourneyActive) {
            JOptionPane.showMessageDialog(this,
                "请先点击「开始旅程」后再保存进度！",
                "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String saveName = JOptionPane.showInputDialog(this,
            "请输入存档名称:",
            "保存旅程进度",
            JOptionPane.PLAIN_MESSAGE);
        
        if (saveName == null || saveName.trim().isEmpty()) {
            return;
        }
        
        java.io.File dir = new java.io.File("saves/journey");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String saveTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        
        java.util.List<int[]> pathCopy = new ArrayList<>();
        for (int[] pos : walkedPath) {
            pathCopy.add(new int[]{pos[0], pos[1]});
        }
        
        JourneySaveData data = new JourneySaveData(
            saveName,
            saveTime,
            currentRow,
            currentCol,
            pathCopy,
            completedStations,
            totalStations,
            isJourneyActive
        );
        
        java.io.File file = new java.io.File(dir, saveName + ".sav");
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(data);
            statusLabel.setText("进度已保存: " + saveName);
            JOptionPane.showMessageDialog(this,
                "旅程进度已保存成功！\n存档名称: " + saveName,
                "保存成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "保存失败: " + e.getMessage(),
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadJourney() {
        java.io.File dir = new java.io.File("saves/journey");
        if (!dir.exists() || dir.listFiles() == null || dir.listFiles().length == 0) {
            JOptionPane.showMessageDialog(this,
                "没有找到任何存档！",
                "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        java.io.File[] saves = dir.listFiles((d, name) -> name.endsWith(".sav"));
        if (saves == null || saves.length == 0) {
            JOptionPane.showMessageDialog(this,
                "没有找到任何存档！",
                "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String[] names = new String[saves.length];
        for (int i = 0; i < saves.length; i++) {
            names[i] = saves[i].getName().replace(".sav", "");
        }
        
        String selected = (String) JOptionPane.showInputDialog(this,
            "选择要读取的存档:",
            "读取旅程进度",
            JOptionPane.QUESTION_MESSAGE,
            null, names, names[0]);
        
        if (selected == null) return;
        
        java.io.File file = new java.io.File(dir, selected + ".sav");
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            JourneySaveData data = (JourneySaveData) ois.readObject();
            
            // 重新加载地图
            loadMapData();
            
            // 恢复状态
            currentRow = data.currentRow;
            currentCol = data.currentCol;
            completedStations = data.completedStations;
            isJourneyActive = data.isJourneyActive;
            
            // 重新计算总车站数（确保与当前地图一致）
            totalStations = 0;
            for (int r = 0; r < map.length; r++) {
                for (int c = 0; c < map[0].length; c++) {
                    if (map[r][c] == 2) totalStations++;
                }
            }
            
            // 恢复路径
            walkedPath = new ArrayList<>();
            if (data.walkedPath != null) {
                for (int[] pos : data.walkedPath) {
                    walkedPath.add(new int[]{pos[0], pos[1]});
                }
            }
            
            // 更新UI
            mapPanel.setMap(map);
            mapPanel.setWalkedPath(walkedPath);
            mapPanel.setCurrentPosition(currentRow, currentCol);
            mapPanel.clearAllPaths();
            
            if (isJourneyActive) {
                enableDirectionButtons(true);
                startJourneyButton.setEnabled(false);
                resetButton.setEnabled(true);
                undoButton.setEnabled(true);
                showPathsButton.setEnabled(false);
                hidePathsButton.setEnabled(false);
                pathSelector.setEnabled(false);
                statusLabel.setText("已加载存档: " + data.saveName + " | 继续旅程！");
            } else {
                enableDirectionButtons(false);
                startJourneyButton.setEnabled(true);
                resetButton.setEnabled(false);
                undoButton.setEnabled(false);
                showPathsButton.setEnabled(true);
                pathSelector.setEnabled(true);
                statusLabel.setText("已加载存档: " + data.saveName);
            }
            
            updateStatus();
            
            JOptionPane.showMessageDialog(this,
                "存档加载成功！\n存档名称: " + data.saveName +
                "\n保存时间: " + data.saveTime,
                "加载成功", JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "加载失败: " + e.getMessage(),
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int[] getDirectionDelta(String dir) {
        switch (dir) {
            case "Up": return new int[]{-1, 0};
            case "Down": return new int[]{1, 0};
            case "Left": return new int[]{0, -1};
            case "Right": return new int[]{0, 1};
            default: return new int[]{0, 0};
        }
    }

    
    class MapPanel extends JPanel {
        private int[][] mapData;
        private java.util.List<java.util.List<String>> allPaths;
        private int selectedPathIndex = -1;
        private int currentPosRow = -1;
        private int currentPosCol = -1;
        private java.util.List<int[]> walkedPath;

        private final int CELL_W = 40;
        private final int CELL_H = 24;
        
        private final java.util.Map<String, int[]> directionMap = new HashMap<>();
        
        public MapPanel() {
            setBackground(new Color(220, 220, 220));
            setPreferredSize(new Dimension(20 * CELL_W, 40 * CELL_H));
            
            directionMap.put("Up", new int[]{-1, 0});
            directionMap.put("Down", new int[]{1, 0});
            directionMap.put("Left", new int[]{0, -1});
            directionMap.put("Right", new int[]{0, 1});
        }
        
        public void setMap(int[][] map) {
            this.mapData = map;
            setPreferredSize(new Dimension(map[0].length * CELL_W, map.length * CELL_H));
            revalidate();
            repaint();
        }
        
        public void setAllPathsWithColors(java.util.List<java.util.List<String>> paths, int selectedIndex) {
            this.allPaths = paths;
            this.selectedPathIndex = selectedIndex;
            repaint();
        }
        
        public void clearAllPaths() {
            this.allPaths = null;
            this.selectedPathIndex = -1;
            repaint();
        }
        
        public void setCurrentPosition(int row, int col) {
            this.currentPosRow = row;
            this.currentPosCol = col;
            repaint();
        }
        
        public void clearCurrentPosition() {
            this.currentPosRow = -1;
            this.currentPosCol = -1;
            repaint();
        }
        
        public void setWalkedPath(java.util.List<int[]> path) {
            this.walkedPath = path;
            repaint();
        }
        
        public void clearWalkedPath() {
            this.walkedPath = null;
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (mapData == null) {
                g2d.drawString("加载地图中...", 20, 20);
                return;
            }
            
            int rows = mapData.length;
            int cols = mapData[0].length;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int x = c * CELL_W;
                    int y = r * CELL_H;
                    
                    Color color = getCellColor(mapData[r][c]);
                    g2d.setColor(color);
                    g2d.fillRect(x, y, CELL_W - 1, CELL_H - 1);
                    
                    g2d.setColor(new Color(180, 180, 180));
                    g2d.drawRect(x, y, CELL_W - 1, CELL_H - 1);
                }
            }

            if (allPaths != null && !allPaths.isEmpty()) {
                g2d.setStroke(new BasicStroke(3));
                
                for (int i = 0; i < allPaths.size(); i++) {
                    java.util.List<String> path = allPaths.get(i);
                    Color pathColor = PATH_COLORS[i % PATH_COLORS.length];
                    if (i == selectedPathIndex) {
                        g2d.setColor(pathColor);
                        g2d.setStroke(new BasicStroke(4));
                    } else {
                        g2d.setColor(new Color(pathColor.getRed(), pathColor.getGreen(), pathColor.getBlue(), 80));
                        g2d.setStroke(new BasicStroke(2));
                    }
                    drawOnePath(g2d, path);
                }
            }

            if (walkedPath != null && walkedPath.size() > 1) {
                g2d.setStroke(new BasicStroke(4));
                g2d.setColor(COLOR_WALKED_PATH);
                drawWalkedPath(g2d);
            }
            
            drawStartAndDest(g2d);
            
            if (currentPosRow >= 0 && currentPosCol >= 0) {
                drawCharacter(g2d, currentPosRow, currentPosCol);
            }
        }
        
        private Color getCellColor(int value) {
            switch (value) {
                case 0: return COLOR_EMPTY;
                case 1: return COLOR_WALL;
                case 2: return COLOR_STATION;
                case 3: return COLOR_DEST;
                default: return Color.PINK;
            }
        }
        
        private void drawOnePath(Graphics2D g2d, java.util.List<String> path) {
            if (path == null || path.isEmpty()) return;
            
            int r = 0, c = 0;
            
            for (String dir : path) {
                int[] delta = directionMap.get(dir);
                if (delta == null) continue;
                
                int nr = r + delta[0];
                int nc = c + delta[1];
                
                int x1 = c * CELL_W + CELL_W / 2;
                int y1 = r * CELL_H + CELL_H / 2;
                int x2 = nc * CELL_W + CELL_W / 2;
                int y2 = nr * CELL_H + CELL_H / 2;
                
                g2d.drawLine(x1, y1, x2, y2);
                
                r = nr;
                c = nc;
            }
        }
        
        private void drawWalkedPath(Graphics2D g2d) {
            if (walkedPath == null || walkedPath.size() < 2) return;
            
            for (int i = 0; i < walkedPath.size() - 1; i++) {
                int[] cur = walkedPath.get(i);
                int[] next = walkedPath.get(i + 1);
                
                int x1 = cur[1] * CELL_W + CELL_W / 2;
                int y1 = cur[0] * CELL_H + CELL_H / 2;
                int x2 = next[1] * CELL_W + CELL_W / 2;
                int y2 = next[0] * CELL_H + CELL_H / 2;
                
                g2d.drawLine(x1, y1, x2, y2);
            }
        }
        
        private void drawStartAndDest(Graphics2D g2d) {

            g2d.setColor(new Color(0, 180, 0));
            g2d.fillOval(2, 2, CELL_W - 5, CELL_H - 5);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, Math.max(8, CELL_H / 3)));
            g2d.drawString("S", CELL_W / 3, CELL_H * 2 / 3);

            int destRow = mapData.length - 1;
            int destCol = mapData[0].length - 1;
            int x = destCol * CELL_W;
            int y = destRow * CELL_H;
            
            g2d.setColor(new Color(200, 0, 0));
            g2d.fillOval(x + 2, y + 2, CELL_W - 5, CELL_H - 5);
            g2d.setColor(Color.WHITE);
            g2d.drawString("D", x + CELL_W / 3, y + CELL_H * 2 / 3);
        }
        
        private void drawCharacter(Graphics2D g2d, int row, int col) {
            int x = col * CELL_W;
            int y = row * CELL_H;

            g2d.setColor(new Color(255, 120, 0));
            g2d.fillOval(x + 2, y + 2, CELL_W - 4, CELL_H - 4);

            g2d.setColor(Color.WHITE);
            g2d.fillOval(x + CELL_W / 4, y + CELL_H / 3, CELL_W / 6, CELL_H / 6);
            g2d.fillOval(x + CELL_W / 2, y + CELL_H / 3, CELL_W / 6, CELL_H / 6);
            
            g2d.setColor(Color.BLACK);
            g2d.fillOval(x + CELL_W / 4 + 1, y + CELL_H / 3 + 1, CELL_W / 10, CELL_H / 10);
            g2d.fillOval(x + CELL_W / 2 + 1, y + CELL_H / 3 + 1, CELL_W / 10, CELL_H / 10);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PixelMapGUI().setVisible(true));
    }
}