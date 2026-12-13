package com.meudinheiro.model;

public enum TransactionType {
    EXPENSE("expense"),
    INCOME("income");

    private final String code;

    TransactionType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
