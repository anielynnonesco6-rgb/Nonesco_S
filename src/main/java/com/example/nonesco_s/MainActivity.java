package com.example.nonesco_s;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView result;
    String input = "";
    boolean lastInputOperator = false;
    boolean hasDot = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        result = findViewById(R.id.textViewResult);
        result.setText("0");
    }

    // APPEND FUNCTION
    private void append(String value) {
        if (value.equals(".")) {
            if (hasDot) return;
            if (input.isEmpty() || lastInputOperator) input += "0";
            hasDot = true;
        }

        if (value.matches("[+\\-*/]")) {
            if (input.isEmpty()) return;
            if (lastInputOperator) return;
            lastInputOperator = true;
            hasDot = false;
        } else {
            lastInputOperator = false;
        }

        input += value;
        result.setText(input);
    }

    // NUMBER BUTTONS
    public void buttonOne(View v){ append("1"); }
    public void buttonTwo(View v){ append("2"); }
    public void buttonThree(View v){ append("3"); }
    public void buttonFour(View v){ append("4"); }
    public void buttonFive(View v){ append("5"); }
    public void buttonSix(View v){ append("6"); }
    public void buttonSeven(View v){ append("7"); }
    public void buttonEight(View v){ append("8"); }
    public void buttonNine(View v){ append("9"); }
    public void buttonZero(View v){ append("0"); }

    // DOT
    public void buttonPoint(View v){ append("."); }

    // OPERATORS
    public void buttonPlus(View v){ append("+"); }
    public void buttonMinus(View v){ append("-"); }
    public void buttonTimes(View v){ append("*"); }
    public void buttonDivide(View v){ append("/"); }

    // CLEAR
    public void buttonClear(View v){
        input = "";
        lastInputOperator = false;
        hasDot = false;
        result.setText("0");
    }

    // BACKSPACE
    public void buttonBack(View v){
        if (!input.isEmpty()) {
            char lastChar = input.charAt(input.length() - 1);

            if (lastChar == '.') hasDot = false;
            if ("+-*/".contains(String.valueOf(lastChar))) lastInputOperator = false;

            input = input.substring(0, input.length() - 1);
            result.setText(input.isEmpty() ? "0" : input);
        }
    }

    // CALCULATE
    public void calculate(View view) {
        if (input.isEmpty()) return;

        double resultValue = evaluate(input);

        if (Double.isNaN(resultValue)) {
            result.setText("Error");
        } else {
            if (resultValue == (long) resultValue) {
                result.setText(String.valueOf((long) resultValue));
                input = String.valueOf((long) resultValue);
            } else {
                result.setText(String.valueOf(resultValue));
                input = String.valueOf(resultValue);
            }

            lastInputOperator = false;
            hasDot = input.contains(".");
        }
    }

    // EVALUATE FUNCTION (NO ERROR - ANDROID SAFE)
    private double evaluate(String expression) {
        try {
            return new Object() {
                int pos = -1, ch;

                void nextChar() {
                    ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
                }

                boolean eat(int charToEat) {
                    while (ch == ' ') nextChar();
                    if (ch == charToEat) {
                        nextChar();
                        return true;
                    }
                    return false;
                }

                double parse() {
                    nextChar();
                    return parseExpression();
                }

                double parseExpression() {
                    double x = parseTerm();
                    for (;;) {
                        if (eat('+')) x += parseTerm();
                        else if (eat('-')) x -= parseTerm();
                        else return x;
                    }
                }

                double parseTerm() {
                    double x = parseFactor();
                    for (;;) {
                        if (eat('*')) x *= parseFactor();
                        else if (eat('/')) x /= parseFactor();
                        else return x;
                    }
                }

                double parseFactor() {
                    if (eat('+')) return parseFactor();
                    if (eat('-')) return -parseFactor();

                    double x;
                    int startPos = this.pos;

                    if ((ch >= '0' && ch <= '9') || ch == '.') {
                        while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                        x = Double.parseDouble(expression.substring(startPos, this.pos));
                    } else {
                        throw new RuntimeException("Invalid");
                    }

                    return x;
                }

            }.parse();
        } catch (Exception e) {
            return Double.NaN;
        }
    }
}