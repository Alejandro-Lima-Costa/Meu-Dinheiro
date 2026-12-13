package com.meudinheiro.model;

public enum PaymentMethod {
    PIX("Pix Instantâneo"),
    CREDIT_CARD("Cartão de Crédito"),
    DEBIT("Débito em Conta"),
    BOLETO("Boleto Bancário"),
    TRANSFER("Transferência / TED");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
