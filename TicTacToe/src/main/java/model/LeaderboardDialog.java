package model;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class LeaderboardDialog extends JDialog {
    private UserManager userManager;

    public LeaderboardDialog(JFrame parent, UserManager userManager) {
        super(parent, "Leaderboard", true);
        this.userManager = userManager;
        initUI();
        setSize(400, 300);
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        // 获取所有用户，按胜率降序排序，胜率相同按总胜场降序
        List<UserManager.User> sortedUsers = userManager.getAllUsers().stream()
                .sorted((u1, u2) -> {
                    double rate1 = u1.getWinRate();
                    double rate2 = u2.getWinRate();
                    if (rate1 != rate2) {
                        return Double.compare(rate2, rate1);
                    } else {
                        return Integer.compare(u2.wins, u1.wins);
                    }
                })
                .collect(Collectors.toList());

        String[] columns = {"Rank", "Username", "Wins", "Losses", "Win Rate"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        int rank = 1;
        for (UserManager.User user : sortedUsers) {
            String winRate = String.format("%.2f%%", user.getWinRate() * 100);
            model.addRow(new Object[]{rank++, user.username, user.wins, user.losses, winRate});
        }

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}