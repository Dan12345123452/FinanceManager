package org.example.model;

import java.math.BigDecimal;

public class Budget {

    private String categoryName;
    private BigDecimal limitAmount;

    public Budget() {
    }

    public Budget(String categoryName, BigDecimal limitAmount) {
        this.categoryName = categoryName;
        this.limitAmount = limitAmount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }
}