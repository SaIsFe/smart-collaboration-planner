
package com.mycompany.smartcollaborationplanner;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.StackedBarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

public class ChartManager {
    private DefaultCategoryDataset dataset;
    private JFreeChart chart;
    private ChartPanel chartPanel;

    public ChartManager() {
        dataset = new DefaultCategoryDataset();
        chart = createStackedBarChart();
        chartPanel = new ChartPanel(chart);
    }

    public ChartPanel getChartPanel() {
        return chartPanel;
    }

    private JFreeChart createStackedBarChart() {
        JFreeChart stackedChart = ChartFactory.createStackedBarChart(
                "User Task Progress (%)",
                "User", "Percent",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );
        CategoryPlot plot = stackedChart.getCategoryPlot();
        plot.setBackgroundPaint(Color.DARK_GRAY);
        plot.setDomainGridlinePaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.WHITE);

        StackedBarRenderer stackedRenderer = new StackedBarRenderer();
        stackedRenderer.setSeriesPaint(0, new Color(50, 205, 50)); 
        stackedRenderer.setSeriesPaint(1, Color.RED); 
        stackedRenderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}%", new java.text.DecimalFormat("0")));
        stackedRenderer.setDefaultItemLabelsVisible(true);
        stackedRenderer.setDefaultItemLabelFont(new Font("Arial", Font.BOLD, 14));
        plot.setRenderer(stackedRenderer);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setRange(0.0, 100.0);

        return stackedChart;
    }

    public void updateChart(ArrayList<User> users, DefaultTableModel tableModel) {
        dataset.clear();
        int totalTasks = tableModel.getRowCount();
        for (User u : users) {
            int assigned = 0;
            int completed = 0;
            for (int i = 0; i < totalTasks; i++) {
                if (u.getName().equals(tableModel.getValueAt(i, 1))) {
                    assigned++;
                    if ("Completed".equals(tableModel.getValueAt(i, 2))) completed++;
                }
            }
            int finishedPerc = (assigned > 0) ? (completed * 100) / assigned : 0;
            int unfinishedPerc = (assigned > 0) ? 100 - finishedPerc : 0;
            dataset.addValue(finishedPerc, "Done", u.getName());
            dataset.addValue(unfinishedPerc, "Undone", u.getName());
        }
        chartPanel.repaint();
    }
}