package com.bank;

import java.math.BigDecimal;

public class Account {
  private BigDecimal balance = BigDecimal.ZERO;

  public BigDecimal getBalance() {
    return balance;
  }

  public void deposit(BigDecimal amount) {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Valor deve ser > 0");
    }
    balance = balance.add(amount);
  }

  public void withdraw(BigDecimal amount) {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Valor deve ser > 0");
    }
    if (amount.compareTo(balance) > 0) {
      throw new IllegalStateException("Saldo insuficiente");
    }
    balance = balance.subtract(amount);
  }
}

