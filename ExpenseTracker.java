import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.general.*;
import org.jfree.data.category.*;

class Expense {
    String name, category;
    double amount;

    Expense(String n, String c, double a) {
        name = n;
        category = c;
        amount = a;
    }
}

public class ExpenseTracker extends JFrame {

    JTextField nameField, amountField, budgetField;
    JComboBox<String> categoryBox;

    DefaultTableModel model;
    JTable table;

    ArrayList<Expense> expenses = new ArrayList<>();

    public ExpenseTracker() {

        setTitle("Smart Expense Analytics Dashboard");
        setSize(950, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== TOP PANEL =====
        JPanel top = new JPanel();

        nameField = new JTextField(8);
        amountField = new JTextField(6);
        budgetField = new JTextField("5000", 6);

        String[] cats = {"Food","Travel","Shopping","Bills","Other"};
        categoryBox = new JComboBox<>(cats);

        JButton addBtn = new JButton("Add");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton totalBtn = new JButton("Total");
        JButton analyticsBtn = new JButton("Analytics");
        JButton pieBtn = new JButton("Pie Chart");
        JButton barBtn = new JButton("Bar Chart");
        JButton saveBtn = new JButton("Save CSV");
        JButton loadBtn = new JButton("Load CSV");

        top.add(new JLabel("Name"));
        top.add(nameField);

        top.add(new JLabel("Amount"));
        top.add(amountField);

        top.add(categoryBox);

        top.add(new JLabel("Budget"));
        top.add(budgetField);

        top.add(addBtn);
        top.add(deleteBtn);
        top.add(clearBtn);
        top.add(totalBtn);
        top.add(analyticsBtn);
        top.add(pieBtn);
        top.add(barBtn);
        top.add(saveBtn);
        top.add(loadBtn);

        add(top, BorderLayout.NORTH);

        // ===== TABLE =====
        model = new DefaultTableModel(new String[]{"Name","Category","Amount"},0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== BUTTON ACTIONS =====
        addBtn.addActionListener(e -> addExpense());
        deleteBtn.addActionListener(e -> deleteExpense());
        clearBtn.addActionListener(e -> clearAll());
        totalBtn.addActionListener(e -> showTotal());
        analyticsBtn.addActionListener(e -> showAnalytics());
        pieBtn.addActionListener(e -> showPieChart());
        barBtn.addActionListener(e -> showBarChart());
        saveBtn.addActionListener(e -> saveCSV());
        loadBtn.addActionListener(e -> loadCSV());

        setVisible(true);
    }

    // ===== ADD =====
    private void addExpense() {
        try {
            String name = nameField.getText().trim();
            double amount = Double.parseDouble(amountField.getText());
            String cat = (String) categoryBox.getSelectedItem();

            expenses.add(new Expense(name,cat,amount));
            model.addRow(new Object[]{name,cat,amount});

            nameField.setText("");
            amountField.setText("");
        }
        catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Enter valid amount!");
        }
    }

    // ===== DELETE =====
    private void deleteExpense() {
        int row = table.getSelectedRow();
        if(row>=0){
            expenses.remove(row);
            model.removeRow(row);
        }
    }

    // ===== CLEAR =====
    private void clearAll() {
        expenses.clear();
        model.setRowCount(0);
    }

    // ===== TOTAL + BUDGET =====
    private void showTotal() {

        double total = expenses.stream().mapToDouble(e->e.amount).sum();
        double budget = Double.parseDouble(budgetField.getText());

        double percent = (total/budget)*100;

        String status;
        if(percent<60) status="🟢 Safe";
        else if(percent<90) status="🟡 Warning";
        else status="🔴 Danger";

        JOptionPane.showMessageDialog(this,
                "Total: ₹"+total+
                        "\nUsed: "+(int)percent+"%"+
                        "\nStatus: "+status);
    }

    // ===== ANALYTICS =====
    private void showAnalytics() {

        if(expenses.isEmpty()){
            JOptionPane.showMessageDialog(this,"No data!");
            return;
        }

        double total = expenses.stream().mapToDouble(e->e.amount).sum();
        double avg = total/expenses.size();

        JOptionPane.showMessageDialog(this,
                "Total: ₹"+total+
                        "\nAverage: ₹"+String.format("%.2f",avg));
    }

    // ===== CATEGORY TOTALS =====
    private Map<String,Double> getCategoryTotals(){

        Map<String,Double> map = new HashMap<>();

        for(Expense e:expenses)
            map.put(e.category,map.getOrDefault(e.category,0.0)+e.amount);

        return map;
    }

    // ===== PIE CHART =====
    private void showPieChart() {

        DefaultPieDataset dataset = new DefaultPieDataset();

        for(var entry:getCategoryTotals().entrySet())
            dataset.setValue(entry.getKey(),entry.getValue());

        JFreeChart chart =
                ChartFactory.createPieChart("Expense Distribution",
                        dataset,true,true,false);

        new ChartFrame("Pie Chart",chart).setVisible(true);
    }

    // ===== BAR CHART =====
    private void showBarChart() {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for(var entry:getCategoryTotals().entrySet())
            dataset.addValue(entry.getValue(),"Amount",entry.getKey());

        JFreeChart chart =
                ChartFactory.createBarChart("Category Expenses",
                        "Category","Amount",dataset);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.getRenderer().setSeriesPaint(0,Color.BLUE);

        new ChartFrame("Bar Chart",chart).setVisible(true);
    }

    // ===== SAVE CSV =====
    private void saveCSV() {

        try(PrintWriter pw=new PrintWriter("expenses.csv")){
            pw.println("Name,Category,Amount");

            for(Expense e:expenses)
                pw.println(e.name+","+e.category+","+e.amount);

            JOptionPane.showMessageDialog(this,"Saved!");
        }
        catch(Exception e){}
    }

    // ===== LOAD CSV =====
    private void loadCSV() {

        try(BufferedReader br=new BufferedReader(new FileReader("expenses.csv"))){

            expenses.clear();
            model.setRowCount(0);

            br.readLine();

            String line;
            while((line=br.readLine())!=null){
                String[] p=line.split(",");

                Expense ex=new Expense(p[0],p[1],Double.parseDouble(p[2]));
                expenses.add(ex);
                model.addRow(new Object[]{ex.name,ex.category,ex.amount});
            }
        }
        catch(Exception e){
            JOptionPane.showMessageDialog(this,"No CSV found!");
        }
    }

    public static void main(String[] args){
        new ExpenseTracker();
    }
}
