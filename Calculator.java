import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class Calculator {
    private final JTextField display = new JTextField("0");
    private String currentInput = "0";
    private Double storedValue;
    private String pendingOperator;
    private boolean startNewNumber = true;
    private boolean showingError;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator().show());
    }

    private void show() {
        JFrame frame = new JFrame("Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(340, 460);
        frame.setMinimumSize(new java.awt.Dimension(300, 400));
        frame.setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.setBackground(new Color(245, 246, 248));

        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 34));
        display.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        display.setBackground(Color.WHITE);
        content.add(display, BorderLayout.NORTH);

        JPanel calculator = new JPanel(new BorderLayout(8, 8));
        calculator.setOpaque(false);

        JPanel controls = new JPanel(new GridLayout(1, 2, 8, 0));
        controls.setOpaque(false);
        controls.add(createButton("Clear"));
        controls.add(createButton("Backspace"));
        calculator.add(controls, BorderLayout.NORTH);

        String[][] keys = {
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "=", "+"}
        };
        JPanel keypad = new JPanel(new GridLayout(4, 4, 8, 8));
        keypad.setOpaque(false);
        for (String[] row : keys) {
            for (String key : row) {
                keypad.add(createButton(key));
            }
        }
        calculator.add(keypad, BorderLayout.CENTER);

        content.add(calculator, BorderLayout.CENTER);
        frame.setContentPane(content);
        frame.setVisible(true);
    }

    private JButton createButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
        button.setFocusPainted(false);
        button.setMargin(new Insets(8, 4, 8, 4));
        button.addActionListener(event -> handleInput(label));

        if ("=".equals(label)) {
            button.setBackground(new Color(45, 115, 210));
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(Color.WHITE);
        }
        return button;
    }

    private void handleInput(String input) {
        if ("Clear".equals(input)) {
            clear();
        } else if ("Backspace".equals(input)) {
            backspace();
        } else if (".".equals(input)) {
            addDecimalPoint();
        } else if ("=".equals(input)) {
            calculateResult();
        } else if (isOperator(input)) {
            chooseOperator(input);
        } else {
            addDigit(input);
        }
    }

    private void addDigit(String digit) {
        if (showingError) {
            clear();
        }
        if (startNewNumber || "0".equals(currentInput)) {
            currentInput = digit;
            startNewNumber = false;
        } else {
            currentInput += digit;
        }
        updateDisplay();
    }

    private void addDecimalPoint() {
        if (showingError) {
            clear();
        }
        if (startNewNumber) {
            currentInput = "0.";
            startNewNumber = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        updateDisplay();
    }

    private void chooseOperator(String operator) {
        if (showingError) {
            return;
        }
        if (pendingOperator != null && !startNewNumber) {
            if (!applyPendingOperation(Double.parseDouble(currentInput))) {
                return;
            }
        } else if (storedValue == null) {
            storedValue = Double.parseDouble(currentInput);
        }
        pendingOperator = operator;
        startNewNumber = true;
    }

    private void calculateResult() {
        if (pendingOperator == null || startNewNumber || showingError) {
            return;
        }
        if (applyPendingOperation(Double.parseDouble(currentInput))) {
            pendingOperator = null;
            storedValue = null;
            startNewNumber = true;
        }
    }

    private boolean applyPendingOperation(double rightValue) {
        double result;
        switch (pendingOperator) {
            case "+":
                result = storedValue + rightValue;
                break;
            case "-":
                result = storedValue - rightValue;
                break;
            case "*":
                result = storedValue * rightValue;
                break;
            case "/":
                if (rightValue == 0) {
                    showError();
                    return false;
                }
                result = storedValue / rightValue;
                break;
            default:
                return false;
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            showError();
            return false;
        }
        currentInput = BigDecimal.valueOf(result).stripTrailingZeros().toPlainString();
        storedValue = result;
        updateDisplay();
        return true;
    }

    private void backspace() {
        if (showingError) {
            clear();
            return;
        }
        if (startNewNumber) {
            return;
        }
        if (currentInput.length() <= 1
                || (currentInput.length() == 2 && currentInput.startsWith("-"))) {
            currentInput = "0";
            startNewNumber = true;
        } else {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        }
        updateDisplay();
    }

    private void clear() {
        currentInput = "0";
        storedValue = null;
        pendingOperator = null;
        startNewNumber = true;
        showingError = false;
        updateDisplay();
    }

    private void showError() {
        currentInput = "0";
        storedValue = null;
        pendingOperator = null;
        startNewNumber = true;
        showingError = true;
        display.setText("Error");
    }

    private void updateDisplay() {
        display.setText(currentInput);
    }

    private boolean isOperator(String input) {
        return "+".equals(input) || "-".equals(input)
                || "*".equals(input) || "/".equals(input);
    }
}