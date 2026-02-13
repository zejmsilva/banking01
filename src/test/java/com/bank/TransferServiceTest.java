package com.bank;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

public class TransferServiceTest {

    private TransferService transferService;
    private Account fromAccount;
    private Account toAccount;

    @BeforeEach
    public void setUp() {
        transferService = new TransferService();
        fromAccount = new Account();
        toAccount = new Account();
    }

    @Test
    public void testValidTransfer() {
        // Deposit initial balance in fromAccount
        fromAccount.deposit(new BigDecimal("200.00"));
        // Transfer amount
        BigDecimal transferAmount = new BigDecimal("50.00");
        transferService.transfer(fromAccount, toAccount, transferAmount);
        // Check balances
        assertEquals(new BigDecimal("150.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("50.00"), toAccount.getBalance());
    }

    @Test
    public void testOriginAccountNull() {
        BigDecimal transferAmount = new BigDecimal("50.00");
        assertThrows(NullPointerException.class, () -> transferService.transfer(null, toAccount, transferAmount));
    }

    @Test
    public void testDestinationAccountNull() {
        BigDecimal transferAmount = new BigDecimal("50.00");
        assertThrows(NullPointerException.class, () -> transferService.transfer(fromAccount, null, transferAmount));
    }

    @Test
    public void testSameAccount() {
        BigDecimal transferAmount = new BigDecimal("50.00");
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(fromAccount, fromAccount, transferAmount));
    }

    @Test
    public void testValueNull() {
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(fromAccount, toAccount, null));
    }

    @Test
    public void testValueZero() {
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(fromAccount, toAccount, BigDecimal.ZERO));
    }

    @Test
    public void testValueZeroExplicit() {
        // Explicit test for zero value to catch boundary mutations (signum() <= 0 vs < 0)
        BigDecimal zeroAmount = BigDecimal.ZERO;
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(fromAccount, toAccount, zeroAmount));
        assertEquals(new BigDecimal("0"), fromAccount.getBalance());
        assertEquals(new BigDecimal("0"), toAccount.getBalance());
    }

    @Test
    public void testValueZeroWithBalance() {
        // Test zero transfer with account that has balance - should reject zero
        fromAccount.deposit(new BigDecimal("100.00"));
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> transferService.transfer(fromAccount, toAccount, BigDecimal.ZERO));
        assertEquals("Valor inválido", exception.getMessage());
        // Original balance should be unchanged
        assertEquals(new BigDecimal("100.00"), fromAccount.getBalance());
        assertEquals(BigDecimal.ZERO, toAccount.getBalance());
    }

    @Test
    public void testValueNegative() {
        BigDecimal transferAmount = new BigDecimal("-10.00");
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(fromAccount, toAccount, transferAmount));
    }

    @Test
    public void testTransferGreaterThanBalance() {
        // Deposit less than transfer amount
        fromAccount.deposit(new BigDecimal("30.00"));
        BigDecimal transferAmount = new BigDecimal("50.00");
        assertThrows(IllegalStateException.class, () -> transferService.transfer(fromAccount, toAccount, transferAmount));
    }

    @Test
    public void testTransferWithEmptyAccounts() {
        // Transfer when both accounts have zero balance
        BigDecimal transferAmount = new BigDecimal("50.00");
        assertThrows(IllegalStateException.class, () -> transferService.transfer(fromAccount, toAccount, transferAmount));
    }

    @Test
    public void testTransferFullBalance() {
        // Transfer the entire balance from one account
        fromAccount.deposit(new BigDecimal("100.00"));
        BigDecimal transferAmount = new BigDecimal("100.00");
        transferService.transfer(fromAccount, toAccount, transferAmount);
        assertEquals(0, fromAccount.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals(new BigDecimal("100.00"), toAccount.getBalance());
    }

    @Test
    public void testMultipleTransfersSequential() {
        // Test multiple transfers in sequence
        fromAccount.deposit(new BigDecimal("500.00"));
        toAccount.deposit(new BigDecimal("100.00"));
        
        // First transfer
        transferService.transfer(fromAccount, toAccount, new BigDecimal("100.00"));
        assertEquals(new BigDecimal("400.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("200.00"), toAccount.getBalance());
        
        // Second transfer
        transferService.transfer(fromAccount, toAccount, new BigDecimal("50.00"));
        assertEquals(new BigDecimal("350.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("250.00"), toAccount.getBalance());
    }

    @Test
    public void testTransferWithLargeAmounts() {
        // Transfer large monetary amounts
        fromAccount.deposit(new BigDecimal("999999.99"));
        BigDecimal transferAmount = new BigDecimal("123456.78");
        transferService.transfer(fromAccount, toAccount, transferAmount);
        assertEquals(new BigDecimal("876543.21"), fromAccount.getBalance());
        assertEquals(new BigDecimal("123456.78"), toAccount.getBalance());
    }

    @Test
    public void testTransferWithSmallAmounts() {
        // Transfer very small amounts
        fromAccount.deposit(new BigDecimal("10.00"));
        BigDecimal transferAmount = new BigDecimal("0.01");
        transferService.transfer(fromAccount, toAccount, transferAmount);
        assertEquals(new BigDecimal("9.99"), fromAccount.getBalance());
        assertEquals(new BigDecimal("0.01"), toAccount.getBalance());
    }

    @Test
    public void testTransferBidirectional() {
        // Test transfer in both directions
        fromAccount.deposit(new BigDecimal("200.00"));
        toAccount.deposit(new BigDecimal("150.00"));
        
        // Transfer from -> to
        transferService.transfer(fromAccount, toAccount, new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("200.00"), toAccount.getBalance());
        
        // Transfer to -> from (reverse)
        transferService.transfer(toAccount, fromAccount, new BigDecimal("75.00"));
        assertEquals(new BigDecimal("225.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("125.00"), toAccount.getBalance());
    }

    @Test
    public void testTransferWithPrecisionHandling() {
        // Test that decimal precision is maintained correctly
        fromAccount.deposit(new BigDecimal("1000.00"));
        BigDecimal transferAmount = new BigDecimal("333.33");
        transferService.transfer(fromAccount, toAccount, transferAmount);
        
        // Verify precision
        assertEquals(new BigDecimal("666.67"), fromAccount.getBalance());
        assertEquals(new BigDecimal("333.33"), toAccount.getBalance());
        
        // Verify sum equals original
        BigDecimal total = fromAccount.getBalance().add(toAccount.getBalance());
        assertEquals(new BigDecimal("1000.00"), total);
    }
}