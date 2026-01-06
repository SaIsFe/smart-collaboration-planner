package com.mycompany.smartcollaborationplanner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import org.jfree.chart.ChartPanel;

public class SmartCollaborationPlanner extends JFrame {
    private ArrayList<User> users = new ArrayList<>();
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> assignCombo1;
    private JComboBox<String> taskTypeCombo;
    private ChartManager chartManager;
    private TaskManager taskManager = new TaskManager();
    private JProgressBar progressBar;
    private JTextArea workerPercentArea;
    private JButton resultBtn;
    private ChartPanel chartPanel;

    public SmartCollaborationPlanner() {
        setTitle("Smart Collaboration Planner");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(25, 25, 50));

        initUI();
    }

    private void initUI() {
        JLabel userLabel = new JLabel("User Name:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(20, 20, 100, 25);
        add(userLabel);

        JTextField userField = new JTextField();
        userField.setBounds(120, 20, 150, 25);
        add(userField);

        JButton addUserBtn = new JButton("Add User");
        styleButton(addUserBtn, Color.GREEN, Color.BLACK);
        addUserBtn.setBounds(280, 15, 150, 35);
        add(addUserBtn);

        JLabel taskLabel = new JLabel("Task Type:");
        taskLabel.setForeground(Color.WHITE);
        taskLabel.setBounds(20, 60, 100, 25);
        add(taskLabel);

        taskTypeCombo = new JComboBox<>(new String[]{"Editing", "Graphing", "Drawing", "Typing"});
        taskTypeCombo.setBounds(120, 60, 150, 25);
        add(taskTypeCombo);

        JLabel assignLabel = new JLabel("Assign To:");
        assignLabel.setForeground(Color.WHITE);
        assignLabel.setBounds(20, 90, 100, 25);
        add(assignLabel);

        assignCombo1 = new JComboBox<>();
        assignCombo1.setBounds(120, 90, 150, 25);
        add(assignCombo1);

        String[] columns = {"Task", "Assigned To", "Status", "Start Time", "Duration"};
        tableModel = new DefaultTableModel(columns, 0);
        taskTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBounds(20, 130, 550, 350);
        add(scrollPane);

        int btnY = 500, btnSpacing = 10, btnHeight = 35;
        JButton addTaskBtn = new JButton("Add Task");
        styleButton(addTaskBtn, Color.YELLOW, Color.BLACK);
        addTaskBtn.setBounds(20, btnY, 120, btnHeight);
        add(addTaskBtn);

        JButton startTaskBtn = new JButton("Start Task");
        styleButton(startTaskBtn, Color.GREEN, Color.BLACK);
        startTaskBtn.setBounds(150, btnY, 120, btnHeight);
        add(startTaskBtn);

        JButton stopTaskBtn = new JButton("Stop Task");
        styleButton(stopTaskBtn, Color.RED, Color.WHITE);
        stopTaskBtn.setBounds(280, btnY, 120, btnHeight);
        add(stopTaskBtn);

        JButton completeTaskBtn = new JButton("Complete Task");
        styleButton(completeTaskBtn, Color.GREEN, Color.BLACK);
        completeTaskBtn.setBounds(410, btnY, 160, btnHeight);
        add(completeTaskBtn);

        btnY += btnHeight + btnSpacing;
        JButton deleteTaskBtn = new JButton("Delete Task");
        styleButton(deleteTaskBtn, Color.RED, Color.WHITE);
        deleteTaskBtn.setBounds(20, btnY, 140, btnHeight);
        add(deleteTaskBtn);

        JButton favoriteTaskBtn = new JButton("Add Favorite Task");
        styleButton(favoriteTaskBtn, Color.YELLOW, Color.BLACK);
        favoriteTaskBtn.setBounds(170, btnY, 160, btnHeight);
        add(favoriteTaskBtn);

        JButton summaryBtn = new JButton("Show Summary");
        styleButton(summaryBtn, Color.GREEN, Color.BLACK);
        summaryBtn.setBounds(340, btnY, 160, btnHeight);
        add(summaryBtn);

        chartManager = new ChartManager();
        chartPanel = chartManager.getChartPanel(); 
        chartPanel.setBounds(600, 60, 450, 300);
        add(chartPanel);

        resultBtn = new JButton("Result");
        styleButton(resultBtn, new Color(0,123,255), Color.WHITE);
        resultBtn.setBounds(chartPanel.getX() + (chartPanel.getWidth()-120)/2,
                chartPanel.getY() + chartPanel.getHeight() + 10, 120, 35);
        add(resultBtn);

        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(chartPanel.getX(), resultBtn.getY()+45, chartPanel.getWidth(), 30);
        progressBar.setStringPainted(true);
        add(progressBar);

        workerPercentArea = new JTextArea();
        workerPercentArea.setEditable(false);
        workerPercentArea.setBackground(Color.BLACK);
        workerPercentArea.setForeground(Color.GREEN);
        JScrollPane workerScroll = new JScrollPane(workerPercentArea);
        workerScroll.setBounds(chartPanel.getX(), progressBar.getY()+40, chartPanel.getWidth(), 180);
        add(workerScroll);

        addUserBtn.addActionListener(e -> {
            String name = userField.getText().trim();
            if(!name.isEmpty()) {
                User u = new User(name);
                users.add(u);
                assignCombo1.addItem(name);
                userField.setText("");
                updateWorkerPercent();
            }
        });

        addTaskBtn.addActionListener(e -> addTask());
        startTaskBtn.addActionListener(e -> taskManager.startTask(taskTable, tableModel));
        stopTaskBtn.addActionListener(e -> taskManager.stopTask(taskTable, tableModel));
        completeTaskBtn.addActionListener(e -> completeTask());
        deleteTaskBtn.addActionListener(e -> deleteTask());
        favoriteTaskBtn.addActionListener(e -> addFavoriteTask());
        summaryBtn.addActionListener(e -> showSummary());
        resultBtn.addActionListener(e -> chartManager.updateChart(users, tableModel));

        chartManager.updateChart(users, tableModel);
    }

    private void addTask() {
        String task = (String) taskTypeCombo.getSelectedItem();
        String user = (String) assignCombo1.getSelectedItem();
        if(task!=null && user!=null) {
            tableModel.addRow(new Object[]{task, user, "Pending", "--:--:--", "00:00:00"});
            updateWorkerPercent();
            updateProgress();
        }
    }

    private void completeTask() {
        int row = taskTable.getSelectedRow();
        if(row!=-1) {
            String userName = (String)tableModel.getValueAt(row, 1);
            String status = (String)tableModel.getValueAt(row, 2);
            if(!"Completed".equals(status)) {
                tableModel.setValueAt("Completed", row, 2);
                for(User u : users) {
                    if(u.getName().equals(userName)) u.completeTask();
                }
                updateWorkerPercent();
                updateProgress();
            }
        }
    }

    private void deleteTask() {
        int row = taskTable.getSelectedRow();
        if(row!=-1) {
            String status = (String)tableModel.getValueAt(row, 2);
            String userName = (String)tableModel.getValueAt(row, 1);
            tableModel.removeRow(row);
            if("Completed".equals(status)) {
                for(User u: users){
                    if(u.getName().equals(userName)) u.decrementPoint();
                }
            }
            updateWorkerPercent();
            updateProgress();
        }
    }

    private void addFavoriteTask() {
        String fav = JOptionPane.showInputDialog(this, "Enter your favorite task:");
        if(fav!=null && !fav.trim().isEmpty()) {
            taskTypeCombo.addItem(fav.trim());
            JOptionPane.showMessageDialog(this, fav + " has been added to Task Type!");
        }
    }

    private void showSummary() {
        StringBuilder sb = new StringBuilder("📊 User Productivity Summary:\n\n");
        for(User u : users){
            sb.append(u.getName()).append(" → ").append(u.getPoints()).append(" tasks completed\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateWorkerPercent() {
        StringBuilder sb = new StringBuilder();
        int totalTasks = tableModel.getRowCount();
        for(User u: users){
            int assigned=0, completed=0;
            for(int i=0;i<totalTasks;i++){
                if(u.getName().equals(tableModel.getValueAt(i,1))){
                    assigned++;
                    if("Completed".equals(tableModel.getValueAt(i,2))) completed++;
                }
            }
            int perc = assigned>0 ? (completed*100)/assigned : 0;
            sb.append(u.getName()).append(" → Assigned: ").append(assigned)
                    .append(", Completed: ").append(completed)
                    .append(", Progress: ").append(perc).append("%\n");
        }
        workerPercentArea.setText(sb.toString());
    }

    private void updateProgress() {
        int total = tableModel.getRowCount();
        int completed = 0;
        for(int i=0;i<total;i++){
            if("Completed".equals(tableModel.getValueAt(i,2))) completed++;
        }
        progressBar.setValue(total>0?(completed*100)/total:0);
    }

    private void styleButton(JButton btn, Color bg, Color fg){
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
            SmartCollaborationPlanner s = new SmartCollaborationPlanner();
            s.setVisible(true);
        });
    }
}
        
                