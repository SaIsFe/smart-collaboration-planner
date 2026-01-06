
package com.mycompany.smartcollaborationplanner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.*;

public class TaskManager {
    private Map<Integer, Long> taskStartTimes = new HashMap<>();
    private javax.swing.Timer timer;

    public void startTask(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row != -1 && "Pending".equals(model.getValueAt(row, 2))) {
            model.setValueAt("Running", row, 2);
            model.setValueAt(currentTime(), row, 3);
            taskStartTimes.put(row, System.currentTimeMillis());
            if (timer == null) {
                timer = new javax.swing.Timer(1000, e -> updateDurations(model));
                timer.start();
            }
        } 
        else {
            JOptionPane.showMessageDialog(table, "Select a pending task to start!");
        }
    }

    public void stopTask(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row != -1 && "Running".equals(model.getValueAt(row, 2))) {
            model.setValueAt("Stopped", row, 2);
            taskStartTimes.remove(row);
        } else {
            JOptionPane.showMessageDialog(table, "Select a running task to stop!");
        }
    }

    private void updateDurations(DefaultTableModel model) {
        for (Map.Entry<Integer, Long> entry : taskStartTimes.entrySet()) {
            int row = entry.getKey();
            if (row < model.getRowCount() && "Running".equals(model.getValueAt(row, 2))) {
                long elapsed = System.currentTimeMillis() - entry.getValue();
                model.setValueAt(formatDuration(elapsed), row, 4);
            }
        }
    }

    private String currentTime() {
        Calendar cal = Calendar.getInstance();
        return String.format("%02d:%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND));
    }

    private String formatDuration(long ms) {
        long sec = ms / 1000;
        long h = sec / 3600;
        long m = (sec % 3600) / 60;
        long s = sec % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}