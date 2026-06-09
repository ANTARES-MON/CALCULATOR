package com.calculator.model;

public interface CalculatorOperation {

    String getName();

    String getSymbol();

    double execute(double operand);

    default boolean isUnary() {
        return true;
    }
}
