package calorix;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainApp extends JFrame {

    private JComboBox<String> sexBox;
    private JTextField ageField, weightField, heightField;
    private JComboBox<String> activityBox;
    private JComboBox<String> goalBox;

    private JLabel resultLabel;
    private ChartPanel chartPanel;
    private DefaultTableModel tableModel;
    private JTable resultTable;

    public MainApp() {
        super("Calorie Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel left = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;

        sexBox = new JComboBox<>(new String[] {"FEMALE", "MALE"});
        ageField = new JTextField(6);
        weightField = new JTextField(6);
        heightField = new JTextField(6);

        activityBox = new JComboBox<>(new String[] {
                "1.2 Sedentary", "1.375 Lightly active", "1.55 Moderately active", "1.725 Very active", "1.9 Extra active"
        });
        goalBox = new JComboBox<>(new String[] {"maintain", "lose", "gain"});

        c.gridx=0; c.gridy=0; left.add(new JLabel("Sex:"), c); c.gridx=1; left.add(sexBox, c);
        c.gridx=0; c.gridy++; left.add(new JLabel("Age (years):"), c); c.gridx=1; left.add(ageField, c);
        c.gridx=0; c.gridy++; left.add(new JLabel("Weight (kg):"), c); c.gridx=1; left.add(weightField, c);
        c.gridx=0; c.gridy++; left.add(new JLabel("Height (cm):"), c); c.gridx=1; left.add(heightField, c);
        c.gridx=0; c.gridy++; left.add(new JLabel("Activity:"), c); c.gridx=1; left.add(activityBox, c);
        c.gridx=0; c.gridy++; left.add(new JLabel("Goal:"), c); c.gridx=1; left.add(goalBox, c);

        JButton calcBtn = new JButton("Calculate");
        JButton saveBtn = new JButton("Save CSV");
        JButton clearBtn = new JButton("Clear Table");

        c.gridx=0; c.gridy++; c.gridwidth=2;
        left.add(calcBtn, c);
        c.gridy++; left.add(saveBtn, c);
        c.gridy++; left.add(clearBtn, c);

        resultLabel = new JLabel("Result: — ");
        c.gridy++; left.add(resultLabel, c);

        // Center: chart
        chartPanel = new ChartPanel();

        // Right: table
        String[] cols = {"time","sex","age","weight","height","activity","goal","calories","protein_g","carbs_g","fat_g"};
        tableModel = new DefaultTableModel(cols, 0);
        resultTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(resultTable);

        JSplitPane splitMid = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, chartPanel, tableScroll);
        splitMid.setResizeWeight(0.4);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(left, BorderLayout.WEST);
        getContentPane().add(splitMid, BorderLayout.CENTER);

        // event listeners
        calcBtn.addActionListener(e -> onCalculate());
        saveBtn.addActionListener(e -> onSave());
        clearBtn.addActionListener(e -> tableModel.setRowCount(0));
    }

    private void onCalculate() {
        // validation
        try {
            String sexStr = (String) sexBox.getSelectedItem();
            CalorieCalculator.Sex sex = "MALE".equals(sexStr) ? CalorieCalculator.Sex.MALE : CalorieCalculator.Sex.FEMALE;

            int age = parseIntField(ageField, "age");
            double weight = parseDoubleField(weightField, "weight");
            double height = parseDoubleField(heightField, "height");

            String act = (String) activityBox.getSelectedItem();
            double activityFactor = Double.parseDouble(act.split(" ")[0]);

            String goal = (String) goalBox.getSelectedItem();

            double bmr = CalorieCalculator.calcBMR(sex, age, weight, height);
            double calories = CalorieCalculator.calcDailyCalories(bmr, activityFactor, goal);

            // choose default macro %: protein 30%, carbs 45%, fats 25%
            CalorieCalculator.MacroResult mr = CalorieCalculator.calcMacros(calories, 30.0, 45.0, 25.0);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // add row to table
            tableModel.addRow(new Object[] {
                    timestamp, sexStr, age, weight, height, activityFactor, goal,
                    Math.round(calories*100.0)/100.0,
                    Math.round(mr.proteinGr*10.0)/10.0,
                    Math.round(mr.carbGr*10.0)/10.0,
                    Math.round(mr.fatGr*10.0)/10.0
            });

            resultLabel.setText(String.format("Result: %.2f kcal (BMR %.2f) ", calories, bmr));
            chartPanel.setData(mr.proteinGr, mr.carbGr, mr.fatGr);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Validation error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private int parseIntField(JTextField f, String name) {
        String s = f.getText().trim();
        if (s.isEmpty()) throw new IllegalArgumentException(name + " is required");
        try {
            int v = Integer.parseInt(s);
            if (v <= 0) throw new IllegalArgumentException(name + " must be positive");
            return v;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be an integer");
        }
    }

    private double parseDoubleField(JTextField f, String name) {
        String s = f.getText().trim();
        if (s.isEmpty()) throw new IllegalArgumentException(name + " is required");
        try {
            double v = Double.parseDouble(s);
            if (!Double.isFinite(v) || v <= 0) throw new IllegalArgumentException(name + " must be positive");
            return v;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a number");
        }
    }

    private void onSave() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to save", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("calories.csv"));
        int r = chooser.showSaveDialog(this);
        if (r != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            // write header if file doesn't exist or empty
            if (!file.exists() || file.length() == 0) {
                SaveUtil.saveCsvLine(file, SaveUtil.createCsvHeader());
            }
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String time = tableModel.getValueAt(i,0).toString();
                String sex = tableModel.getValueAt(i,1).toString();
                int age = Integer.parseInt(tableModel.getValueAt(i,2).toString());
                double weight = Double.parseDouble(tableModel.getValueAt(i,3).toString());
                double height = Double.parseDouble(tableModel.getValueAt(i,4).toString());
                double activity = Double.parseDouble(tableModel.getValueAt(i,5).toString());
                String goal = tableModel.getValueAt(i,6).toString();
                double calories = Double.parseDouble(tableModel.getValueAt(i,7).toString());
                double protein = Double.parseDouble(tableModel.getValueAt(i,8).toString());
                double carbs = Double.parseDouble(tableModel.getValueAt(i,9).toString());
                double fat = Double.parseDouble(tableModel.getValueAt(i,10).toString());

                String csv = SaveUtil.createCsvLine(time, sex, age, weight, height, activity, goal, calories, protein, carbs, fat);
                SaveUtil.saveCsvLine(file, csv);
            }
            JOptionPane.showMessageDialog(this, "Saved to " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}
