import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class Calculator {

    int boardWidth = 360;
    int boardHeight = 540;

    Color customLightGray = new Color(212, 212, 210);
    Color customDarkGray = new Color(80, 80, 80);
    Color customBlack = new Color(28, 28, 28);
    Color customOrange = new Color(255, 149, 0);

    String[] buttonValues = {
            "AC", "+/-", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "√", "="
    };

    String[] rightSymbols = { "÷", "×", "-", "+", "=" };
    String[] topSymbols = { "AC", "+/-", "%" };

    JFrame frame = new JFrame("Calculator");
    JLabel displayLabel = new JLabel();
    JPanel displayPanel = new JPanel();
    JPanel buttonsPanel = new JPanel();

    // Operators (A+B, A-B, A×B, A÷B)
    String A = "0";
    String operator = null;
    String B = null;
    boolean waitingForSecondOperand = false;
    boolean isResultDisplayed = false;

    Calculator() {
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        displayLabel.setBackground(customBlack);
        displayLabel.setForeground(Color.white);
        displayLabel.setFont(new Font("Arial", Font.PLAIN, 80));
        displayLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        displayLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        displayLabel.setText("0");
        displayLabel.setOpaque(true);

        displayPanel.setLayout(new BorderLayout());
        displayPanel.setPreferredSize(new Dimension(boardWidth, 110));
        displayPanel.add(displayLabel);
        frame.add(displayPanel, BorderLayout.NORTH);

        buttonsPanel.setLayout(new GridLayout(5, 4));
        buttonsPanel.setBackground(customBlack);
        frame.add(buttonsPanel);

        for (int i = 0; i < buttonValues.length; i++) {
            JButton button = new JButton();
            String buttonValue = buttonValues[i];
            button.setFont(new Font("Arial", Font.PLAIN, 30));
            button.setText(buttonValue);
            button.setFocusable(false);
            button.setBorder(new LineBorder(customBlack));

            if (Arrays.asList(topSymbols).contains(buttonValue)) {
                button.setBackground(customLightGray);
                button.setForeground(customBlack);
            } else if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                button.setBackground(customOrange);
                button.setForeground(Color.white);
            } else {
                button.setBackground(customDarkGray);
                button.setForeground(Color.white);
            }

            buttonsPanel.add(button);

            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JButton button = (JButton) e.getSource();
                    String buttonValue = button.getText();

                    if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                        if (buttonValue.equals("=")) {
                            if (A != null && operator != null && !displayLabel.getText().equals("Error")) {
                                B = displayLabel.getText();
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);

                                String result = calculate(numA, numB, operator);
                                updateDisplay(result);
                                clearAll();
                                isResultDisplayed = true;
                            }
                        } else if ("+-×÷".contains(buttonValue)) {
                            if (displayLabel.getText().equals("Error")) {
                                return;
                            }
                            if (operator != null && !waitingForSecondOperand) {
                                B = displayLabel.getText();
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);
                                String result = calculate(numA, numB, operator);
                                updateDisplay(result);
                                if (result.equals("Error")) {
                                    clearAll();
                                    isResultDisplayed = true;
                                    return;
                                }
                                A = result;
                            } else if (operator == null) {
                                A = displayLabel.getText();
                            }
                            operator = buttonValue;
                            waitingForSecondOperand = true;
                            isResultDisplayed = false;
                        }

                    } else if (Arrays.asList(topSymbols).contains(buttonValue)) {
                        if (buttonValue.equals("AC")) {
                            clearAll();
                            updateDisplay("0");

                        } else if (buttonValue.equals("+/-")) {
                            if (displayLabel.getText().equals("Error")) {
                                return;
                            }
                            double numDisplay = Double.parseDouble(displayLabel.getText());
                            numDisplay *= -1;
                            updateDisplay(removeZeroDecimal(numDisplay));

                        } else if (buttonValue.equals("%")) {
                            if (displayLabel.getText().equals("Error")) {
                                return;
                            }
                            double numDisplay = Double.parseDouble(displayLabel.getText());
                            numDisplay /= 100;
                            updateDisplay(removeZeroDecimal(numDisplay));
                        }

                    } else { // digits, ., or √
                        if (buttonValue.equals("√")) {
                            if (displayLabel.getText().equals("Error")) {
                                return;
                            }
                            double numDisplay = Double.parseDouble(displayLabel.getText());
                            if (numDisplay < 0) {
                                updateDisplay("Error");
                                clearAll();
                            } else {
                                updateDisplay(removeZeroDecimal(Math.sqrt(numDisplay)));
                            }
                            waitingForSecondOperand = false;
                            isResultDisplayed = true;
                        } else if (buttonValue.equals(".")) {
                            if (waitingForSecondOperand || isResultDisplayed || displayLabel.getText().equals("Error")) {
                                updateDisplay("0.");
                                waitingForSecondOperand = false;
                                isResultDisplayed = false;
                            } else if (!displayLabel.getText().contains(buttonValue)) {
                                updateDisplay(displayLabel.getText() + buttonValue);
                            }
                        } else if ("0123456789".contains(buttonValue)) {
                            if (waitingForSecondOperand || isResultDisplayed || displayLabel.getText().equals("0") || displayLabel.getText().equals("Error")) {
                                updateDisplay(buttonValue);
                                waitingForSecondOperand = false;
                                isResultDisplayed = false;
                            } else {
                                updateDisplay(displayLabel.getText() + buttonValue);
                            }
                        }
                    }
                }

            });

        }

        frame.setVisible(true);
    }

    String calculate(double numA, double numB, String op) {
        if (op.equals("+")) {
            return removeZeroDecimal(numA + numB);
        } else if (op.equals("-")) {
            return removeZeroDecimal(numA - numB);
        } else if (op.equals("×")) {
            return removeZeroDecimal(numA * numB);
        } else if (op.equals("÷")) {
            if (numB == 0) {
                return "Error";
            }
            return removeZeroDecimal(numA / numB);
        }
        return "Error";
    }

    void updateDisplay(String text) {
        if (text.length() <= 7) {
            displayLabel.setFont(new Font("Arial", Font.PLAIN, 80));
        } else if (text.length() <= 10) {
            displayLabel.setFont(new Font("Arial", Font.PLAIN, 56));
        } else if (text.length() <= 14) {
            displayLabel.setFont(new Font("Arial", Font.PLAIN, 40));
        } else {
            displayLabel.setFont(new Font("Arial", Font.PLAIN, 30));
        }
        displayLabel.setText(text);
    }

    void clearAll() {
        A = "0";
        operator = null;
        B = null;
        waitingForSecondOperand = false;
        isResultDisplayed = false;
    }

    String removeZeroDecimal(double numDisplay) {
        if (Double.isNaN(numDisplay) || Double.isInfinite(numDisplay)) {
            return "Error";
        }
        if (numDisplay == 0) {
            return "0";
        }
        if (numDisplay % 1 == 0 && Math.abs(numDisplay) < 1e15) {
            return Long.toString((long) numDisplay);
        }
        BigDecimal bd = BigDecimal.valueOf(numDisplay)
                .round(new MathContext(10, RoundingMode.HALF_UP))
                .stripTrailingZeros();
        if (Math.abs(numDisplay) >= 1e10 || Math.abs(numDisplay) < 1e-6) {
            return bd.toString();
        }
        return bd.toPlainString();
    }

}
