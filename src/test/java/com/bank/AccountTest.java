package com.bank;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

public class AccountTest {

    private Account account;

    @BeforeEach
    public void setUp() {
        account = new Account();
    }

    @Test
    public void testValidDeposit() {
        BigDecimal depositAmount = new BigDecimal("100.50");
        account.deposit(depositAmount);
        assertEquals(new BigDecimal("100.50"), account.getBalance());
    }

    @Test
    public void testDepositNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(null));
    }

    @Test
    public void testDepositZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
    }

    @Test
    public void testDepositNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-10.00")));
    }

    @Test
    public void testValidWithdrawal() {
        account.deposit(new BigDecimal("200.00"));
        BigDecimal withdrawAmount = new BigDecimal("50.00");
        account.withdraw(withdrawAmount);
        assertEquals(new BigDecimal("150.00"), account.getBalance());
    }

    @Test
    public void testWithdrawNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(null));
    }

    @Test
    public void testWithdrawZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(BigDecimal.ZERO));
    }

    @Test
    public void testWithdrawNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-10.00")));
    }

    @Test
    public void testWithdrawAboveBalance() {
        account.deposit(new BigDecimal("50.00"));
        BigDecimal withdrawAmount = new BigDecimal("100.00");
        assertThrows(IllegalStateException.class, () -> account.withdraw(withdrawAmount));
    }

    @Test
    public void testMultipleDeposits() {
        account.deposit(new BigDecimal("100.00"));
        account.deposit(new BigDecimal("50.00"));
        account.deposit(new BigDecimal("25.00"));
        assertEquals(new BigDecimal("175.00"), account.getBalance());
    }

    @Test
    public void testWithdrawToZeroBalance() {
        account.deposit(new BigDecimal("100.00"));
        account.withdraw(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    public void testRepeatedDepositWithdrawSequence() {
        account.deposit(new BigDecimal("100.00"));
        account.withdraw(new BigDecimal("50.00"));
        account.deposit(new BigDecimal("25.00"));
        account.withdraw(new BigDecimal("25.00"));
        account.deposit(new BigDecimal("10.00"));
        assertEquals(new BigDecimal("60.00"), account.getBalance());
    }

    @Test
    public void testBigDecimalPrecision() {
        account.deposit(new BigDecimal("0.10"));
        account.deposit(new BigDecimal("0.20"));
        assertEquals(new BigDecimal("0.30"), account.getBalance());
    }
}