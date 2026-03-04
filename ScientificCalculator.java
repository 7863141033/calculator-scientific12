import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class ScientificCalculator extends JFrame {
    private JTextField display;
    private JTextArea historyArea;
    private StringBuilder currentInput;
    private double lastResult;
    private String lastOperator;
    private boolean newNumber;
    private ArrayList<String> history;

    public ScientificCalculator() {
        setTitle("Scientific Calculator");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        
        currentInput = new StringBuilder();
        history = new ArrayList<>();
        lastResult = 0;
        lastOperator = "";
        newNumber = true;

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(30, 30, 30));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left side - Calculator
        JPanel calculatorPanel = new JPanel(new BorderLayout(10, 10));
        calculatorPanel.setBackground(new Color(30, 30, 30));

        // Display
        display = new JTextField("0");
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 32));
        display.setBackground(new Color(26, 26, 26));
        display.setForeground(new Color(0, 217, 255));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBorder(BorderFactory.createLineBorder(new Color(102, 126, 234), 2));
        calculatorPanel.add(display, BorderLayout.NORTH);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new GridLayout(7, 4, 10, 10));
        buttonsPanel.setBackground(new Color(30, 30, 30));

        // Standard calculator buttons
        String[] buttonLabels = {
            "AC", "÷", "×", "⌫",
            "7", "8", "9", "-",
            "4", "5", "6", "+",
            "1", "2", "3", "±",
            "0", ".", "=", "√"
        };

        for (String label : buttonLabels) {
            JButton btn = createButton(label);
            buttonsPanel.add(btn);
        }

        calculatorPanel.add(buttonsPanel, BorderLayout.CENTER);

        // Scientific buttons
        JPanel scientificPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        scientificPanel.setBackground(new Color(30, 30, 30));
        scientificPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(64, 64, 64)),
            "Scientific", JLabel.LEFT, JLabel.TOP,
            new Font("Arial", Font.BOLD, 12),
            new Color(0, 217, 255)
        ));

        String[] scientificLabels = {
            "sin", "cos", "tan", "log",
            "ln", "x²", "xʸ", "π",
            "e", "1/x", "|x|", "("
        };

        for (String label : scientificLabels) {
            JButton btn = createScientificButton(label);
            scientificPanel.add(btn);
        }

        calculatorPanel.add(scientificPanel, BorderLayout.SOUTH);

        // Right side - History
        JPanel historyPanel = new JPanel(new BorderLayout(10, 10));
        historyPanel.setBackground(new Color(30, 30, 30));
        historyPanel.setPreferredSize(new Dimension(250, 600));

        JLabel historyLabel = new JLabel("History");
        historyLabel.setFont(new Font("Arial", Font.BOLD, 16));
        historyLabel.setForeground(new Color(0, 217, 255));
        historyPanel.add(historyLabel, BorderLayout.NORTH);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setBackground(new Color(45, 45, 45));
        historyArea.setForeground(new Color(136, 136, 136));
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        historyArea.setBorder(BorderFactory.createLineBorder(new Color(64, 64, 64), 2));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.getViewport().setBackground(new Color(45, 45, 45));
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        JButton clearHistoryBtn = new JButton("Clear History");
        clearHistoryBtn.setBackground(new Color(255, 71, 87));
        clearHistoryBtn.setForeground(Color.WHITE);
        clearHistoryBtn.setFont(new Font("Arial", Font.BOLD, 12));
        clearHistoryBtn.setFocusPainted(false);
        clearHistoryBtn.addActionListener(e -> clearHistory());
        historyPanel.add(clearHistoryBtn, BorderLayout.SOUTH);

        // Add panels to main
        mainPanel.add(calculatorPanel, BorderLayout.CENTER);
        mainPanel.add(historyPanel, BorderLayout.EAST);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setFocusPainted(false);

        if (label.equals("AC")) {
            btn.setBackground(new Color(255, 71, 87));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> clearDisplay());
        } else if (label.equals("=")) {
            btn.setBackground(new Color(46, 213, 115));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> calculate());
        } else if (label.equals("⌫")) {
            btn.setBackground(new Color(102, 126, 234));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> deleteLast());
        } else if ("÷×-+".contains(label)) {
            btn.setBackground(new Color(102, 126, 234));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> appendOperator(label));
        } else if (label.equals("±")) {
            btn.setBackground(new Color(102, 126, 234));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> toggleSign());
        } else if (label.equals("√")) {
            btn.setBackground(new Color(102, 126, 234));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> sqrt());
        } else {
            btn.setBackground(new Color(58, 58, 58));
            btn.setForeground(Color.WHITE);
            btn.addActionListener(e -> appendNumber(label));
        }

        btn.setBorder(BorderFactory.createRaisedBevelBorder());
        return btn;
    }

    private JButton createScientificButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(new Color(64, 64, 64));
        btn.setForeground(new Color(0, 217, 255));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(102, 126, 234), 2));

        btn.addActionListener(e -> {
            switch (label) {
                case "sin":
                    appendFunction("sin(");
                    break;
                case "cos":
                    appendFunction("cos(");
                    break;
                case "tan":
                    appendFunction("tan(");
                    break;
                case "log":
                    appendFunction("log(");
                    break;
                case "ln":
                    appendFunction("ln(");
                    break;
                case "x²":
                    appendPower();
                    break;
                case "xʸ":
                    appendPower2();
                    break;
                case "π":
                    usePi();
                    break;
                case "e":
                    useE();
                    break;
                case "1/x":
                    appendFunction("1/(");
                    break;
                case "|x|":
                    appendFunction("abs(");
                    break;
                case "(":
                    appendNumber("(");
                    break;
            }
        });

        return btn;
    }

    private void appendNumber(String num) {
        if (newNumber && !num.equals(".")) {
            currentInput.setLength(0);
            newNumber = false;
        }
        currentInput.append(num);
        updateDisplay();
    }

    private void appendOperator(String op) {
        if (currentInput.length() > 0) {
            if (!lastOperator.isEmpty()) {
                calculate();
            } else {
                lastResult = evaluateExpression(currentInput.toString());
            }
            lastOperator = op;
            newNumber = true;
        }
    }

    private void appendFunction(String func) {
        currentInput.append(func);
        updateDisplay();
    }

    private void appendPower() {
        if (currentInput.length() > 0) {
            double val = evaluateExpression(currentInput.toString());
            currentInput.setLength(0);
            currentInput.append(val * val);
            updateDisplay();
        }
    }

    private void appendPower2() {
        appendOperator("^");
    }

    private void usePi() {
        currentInput.append(Math.PI);
        updateDisplay();
    }

    private void useE() {
        currentInput.append(Math.E);
        updateDisplay();
    }

    private void sqrt() {
        if (currentInput.length() > 0) {
            double val = evaluateExpression(currentInput.toString());
            currentInput.setLength(0);
            currentInput.append(Math.sqrt(val));
            updateDisplay();
        }
    }

    private void toggleSign() {
        if (currentInput.length() > 0) {
            double val = evaluateExpression(currentInput.toString());
            currentInput.setLength(0);
            currentInput.append(-val);
            updateDisplay();
        }
    }

    private void deleteLast() {
        if (currentInput.length() > 0) {
            currentInput.deleteCharAt(currentInput.length() - 1);
        }
        if (currentInput.length() == 0) {
            currentInput.append("0");
        }
        updateDisplay();
    }

    private void calculate() {
        if (currentInput.length() > 0 && !lastOperator.isEmpty()) {
            double secondOperand = evaluateExpression(currentInput.toString());
            double result = 0;

            switch (lastOperator) {
                case "÷":
                    result = lastResult / secondOperand;
                    break;
                case "×":
                    result = lastResult * secondOperand;
                    break;
                case "-":
                    result = lastResult - secondOperand;
                    break;
                case "+":
                    result = lastResult + secondOperand;
                    break;
                case "^":
                    result = Math.pow(lastResult, secondOperand);
                    break;
            }

            String calculation = lastResult + " " + lastOperator + " " + secondOperand + " = " + result;
            history.add(calculation);
            updateHistoryDisplay();

            currentInput.setLength(0);
            currentInput.append(result);
            updateDisplay();
            lastOperator = "";
            newNumber = true;
        }
    }

    private void clearDisplay() {
        currentInput.setLength(0);
        currentInput.append("0");
        lastOperator = "";
        lastResult = 0;
        newNumber = true;
        updateDisplay();
    }

    private void clearHistory() {
        history.clear();
        updateHistoryDisplay();
    }

    private double evaluateExpression(String expression) {
        try {
            // Handle trigonometric functions
            expression = expression.replace("sin(", "");
            expression = expression.replace("cos(", "");
            expression = expression.replace("tan(", "");
            expression = expression.replace("log(", "");
            expression = expression.replace("ln(", "");
            expression = expression.replace("1/(", "");
            expression = expression.replace("abs(", "");
            expression = expression.replace(")", "");

            if (expression.contains("sin")) {
                double val = Double.parseDouble(expression.replace("sin", ""));
                return Math.sin(Math.toRadians(val));
            } else if (expression.contains("cos")) {
                double val = Double.parseDouble(expression.replace("cos", ""));
                return Math.cos(Math.toRadians(val));
            } else if (expression.contains("tan")) {
                double val = Double.parseDouble(expression.replace("tan", ""));
                return Math.tan(Math.toRadians(val));
            } else if (expression.contains("log")) {
                double val = Double.parseDouble(expression.replace("log", ""));
                return Math.log10(val);
            } else if (expression.contains("ln")) {
                double val = Double.parseDouble(expression.replace("ln", ""));
                return Math.log(val);
            } else if (expression.contains("abs")) {
                double val = Double.parseDouble(expression.replace("abs", ""));
                return Math.abs(val);
            }

            return Double.parseDouble(expression);
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateDisplay() {
        String text = currentInput.toString();
        if (text.isEmpty()) {
            text = "0";
        }
        display.setText(text);
    }

    private void updateHistoryDisplay() {
        historyArea.setText("");
        for (int i = history.size() - 1; i >= 0; i--) {
            historyArea.append(history.get(i) + "\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ScientificCalculator());
    }
}
