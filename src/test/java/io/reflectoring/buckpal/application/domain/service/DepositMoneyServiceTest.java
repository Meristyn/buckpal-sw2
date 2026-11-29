package io.reflectoring.buckpal.application.domain.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import io.reflectoring.buckpal.application.domain.model.Account;
import io.reflectoring.buckpal.application.domain.model.Account.AccountId;
import io.reflectoring.buckpal.application.domain.model.ActivityWindow;
import io.reflectoring.buckpal.application.domain.model.Money;
import io.reflectoring.buckpal.application.port.in.DepositMoneyCommand;
import io.reflectoring.buckpal.application.port.out.AccountLock;
import io.reflectoring.buckpal.application.port.out.LoadAccountPort;
import io.reflectoring.buckpal.application.port.out.UpdateAccountStatePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepositMoneyServiceTest {

    @Mock
    private LoadAccountPort loadAccountPort;

    @Mock
    private AccountLock accountLock;

    @Mock
    private UpdateAccountStatePort updateAccountStatePort;

    @Mock
    private Account account;

    @InjectMocks
    private DepositMoneyService depositMoneyService;

    @Test
    void depositSucceeds() {
        // Arrange (Inicializar)
        AccountId targetAccountId = new AccountId(1L);
        Money amount = Money.of(500L);
        DepositMoneyCommand command = new DepositMoneyCommand(targetAccountId, amount);

        when(loadAccountPort.loadAccount(eq(targetAccountId), any(LocalDateTime.class)))
                .thenReturn(account);
        when(account.getId()).thenReturn(java.util.Optional.of(targetAccountId));
        when(account.deposit(eq(amount), any(AccountId.class))).thenReturn(true);

        // Act (Ejecutar)
        boolean success = depositMoneyService.depositMoney(command);

        // Assert (Verificar)
        assertTrue(success);
        verify(accountLock, times(1)).lockAccount(targetAccountId);
        verify(account, times(1)).deposit(eq(amount), any(AccountId.class));
        verify(updateAccountStatePort, times(1)).updateActivities(account);
        verify(accountLock, times(1)).releaseAccount(targetAccountId);
    }

    @Test
    void depositIncreasesCalculatedBalanceByDepositedAmount() {
        // Arrange: cuenta real (sin mockear) con saldo inicial de 1000
        AccountId targetAccountId = new AccountId(1L);
        Money initialBalance = Money.of(1000L);
        Money depositAmount = Money.of(500L);
        Account realAccount = Account.withId(
                targetAccountId,
                initialBalance,
                new ActivityWindow(new ArrayList<>()));

        when(loadAccountPort.loadAccount(eq(targetAccountId), any(LocalDateTime.class)))
                .thenReturn(realAccount);

        // Act
        boolean success = depositMoneyService.depositMoney(
                new DepositMoneyCommand(targetAccountId, depositAmount));

        // Assert: tras depositar 500, calculateBalance() debe ser 1500
        assertTrue(success);
        assertEquals(Money.of(1500L), realAccount.calculateBalance());
    }
}