package com.example.calculator_2022_3_60_180;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    TextView tvDisplay;
    String expression = "0";
    boolean justEvaluated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });

        tvDisplay = findViewById(R.id.tvDisplay);

        setNumberButton(R.id.btn0, "0");
        setNumberButton(R.id.btn1, "1");
        setNumberButton(R.id.btn2, "2");
        setNumberButton(R.id.btn3, "3");
        setNumberButton(R.id.btn4, "4");
        setNumberButton(R.id.btn5, "5");
        setNumberButton(R.id.btn6, "6");
        setNumberButton(R.id.btn7, "7");
        setNumberButton(R.id.btn8, "8");
        setNumberButton(R.id.btn9, "9");

        setOperatorButton(R.id.btnAdd, "+");
        setOperatorButton(R.id.btnSubtract, "-");
        setOperatorButton(R.id.btnMultiply, "×");
        setOperatorButton(R.id.btnDivide, "÷");

        Button btnDecimal = findViewById(R.id.btnDecimal);
        btnDecimal.setOnClickListener(v -> addDecimal());

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> deleteLastCharacter());

        Button btnEquals = findViewById(R.id.btnEquals);
        btnEquals.setOnClickListener(v -> calculateResult());

        updateDisplay();
    }

    private void setNumberButton(int id, String number) {
        Button button = findViewById(id);

        button.setOnClickListener(v -> {
            if (justEvaluated || expression.equals("Error")) {
                expression = "0";
                justEvaluated = false;
            }

            if (expression.equals("0")) {
                expression = number;
            } else {
                expression += number;
            }

            updateDisplay();
        });
    }

    private void setOperatorButton(int id, String operator) {
        Button button = findViewById(id);

        button.setOnClickListener(v -> {
            if (expression.equals("Error")) {
                expression = "0";
            }

            justEvaluated = false;

            char last = expression.charAt(expression.length() - 1);

            if (isOperator(last)) {
                if (operator.equals("-") && last != '-') {
                    expression += operator;
                } else {
                    expression = expression.substring(
                            0, expression.length() - 1) + operator;
                }
            } else if (last == '.') {
                expression += "0" + operator;
            } else {
                expression += operator;
            }

            updateDisplay();
        });
    }

    private void addDecimal() {
        if (expression.equals("Error") || justEvaluated) {
            expression = "0";
            justEvaluated = false;
        }

        int lastOperator = Math.max(
                Math.max(expression.lastIndexOf("+"),
                        expression.lastIndexOf("-")),
                Math.max(expression.lastIndexOf("×"),
                        expression.lastIndexOf("÷"))
        );

        String currentNumber = expression.substring(lastOperator + 1);

        if (currentNumber.contains(".")) {
            return;
        }

        if (currentNumber.isEmpty()) {
            expression += "0.";
        } else {
            expression += ".";
        }

        updateDisplay();
    }

    private void deleteLastCharacter() {
        if (expression.equals("Error") || expression.length() <= 1) {
            expression = "0";
        } else {
            expression = expression.substring(0, expression.length() - 1);
        }

        justEvaluated = false;
        updateDisplay();
    }

    private void calculateResult() {
        try {
            if (expression.equals("Error")) {
                return;
            }

            char last = expression.charAt(expression.length() - 1);

            if (isOperator(last) || last == '.') {
                throw new IllegalArgumentException();
            }

            ExpressionParser parser = new ExpressionParser(expression);
            double result = parser.parse();

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new ArithmeticException();
            }

            expression = BigDecimal.valueOf(result)
                    .stripTrailingZeros()
                    .toPlainString();

            justEvaluated = true;
            updateDisplay();

        } catch (Exception e) {
            expression = "Error";
            justEvaluated = true;
            updateDisplay();
        }
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }

    private void updateDisplay() {
        tvDisplay.setText(expression);
    }
    private static class ExpressionParser {

        private final String input;
        private int position = 0;

        ExpressionParser(String input) {
            this.input = input;
        }

        private double parseExpression() {
            double value = parseTerm();

            while (position < input.length()) {
                char operator = input.charAt(position);

                if (operator == '+') {
                    position++;
                    value += parseTerm();
                } else if (operator == '-') {
                    position++;
                    value -= parseTerm();
                } else {
                    break;
                }
            }

            return value;
        }

        private double parseTerm() {
            double value = parseFactor();

            while (position < input.length()) {
                char operator = input.charAt(position);

                if (operator == '×') {
                    position++;
                    value *= parseFactor();
                } else if (operator == '÷') {
                    position++;
                    double divisor = parseFactor();

                    if (divisor == 0) {
                        throw new ArithmeticException();
                    }

                    value /= divisor;
                } else {
                    break;
                }
            }

            return value;
        }

        private double parseFactor() {
            if (position < input.length()
                    && input.charAt(position) == '-') {
                position++;
                return -parseFactor();
            }

            int start = position;

            while (position < input.length()) {
                char c = input.charAt(position);

                if (Character.isDigit(c) || c == '.') {
                    position++;
                } else {
                    break;
                }
            }

            if (start == position) {
                throw new IllegalArgumentException();
            }

            return Double.parseDouble(input.substring(start, position));
        }

        double parse() {
            double result = parseExpression();

            if (position != input.length()) {
                throw new IllegalArgumentException();
            }

            return result;
        }
    }
}
