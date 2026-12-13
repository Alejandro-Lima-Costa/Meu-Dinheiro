package com.meudinheiro.model;

public enum TransactionCategory {
    ALIMENTACAO("Alimentação", "#F59E0B", false),
    MORADIA("Moradia", "#6366F1", false),
    TRANSPORTE("Transporte", "#3B82F6", false),
    LAZER("Lazer", "#EC4899", false),
    SAUDE("Saúde", "#10B981", false),
    EDUCACAO("Educação", "#8B5CF6", false),
    ASSINATURAS("Assinaturas", "#06B6D4", false),
    COMPRAS("Compras", "#F97316", false),
    SALARIO("Salário", "#22C55E", true),
    INVESTIMENTOS("Investimentos", "#14B8A6", true),
    FREELANCE("Freelance", "#10B981", true),
    RENDA_EXTRA("Renda Extra", "#34D399", true),
    ALUGUEL("Aluguel", "#059669", true),
    OUTROS("Outros", "#64748B", false);

    private final String label;
    private final String color;
    private final boolean incomeCategory;

    TransactionCategory(String label, String color, boolean incomeCategory) {
        this.label = label;
        this.color = color;
        this.incomeCategory = incomeCategory;
    }

    public String getLabel() {
        return label;
    }

    public String getColor() {
        return color;
    }

    public boolean isIncomeCategory() {
        return incomeCategory;
    }

    public static TransactionCategory fromLabel(String value) {
        if (value == null) return OUTROS;
        for (TransactionCategory c : values()) {
            if (c.name().equalsIgnoreCase(value) || c.label.equalsIgnoreCase(value)) {
                return c;
            }
        }
        return OUTROS;
    }
}
