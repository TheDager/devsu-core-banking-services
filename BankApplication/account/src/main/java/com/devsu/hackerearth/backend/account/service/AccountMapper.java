package com.devsu.hackerearth.backend.account.service;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

final public class AccountMapper {

  private AccountMapper() {
  }

  static AccountDto toAccountDto(Account account) {
    return new AccountDto(account.getId(), account.getNumber(), account.getType(), account.getInitialAmount(),
        account.isActive(), account.getClientId());
  }

  static TransactionDto toTransactionDto(Transaction transaction){
    return new TransactionDto(transaction.getId(), transaction.getDate(), transaction.getType(), transaction.getAmount(), transaction.getBalance(), transaction.getAccountId());
  }

  static BankStatementDto toStatement(Transaction transaction, Account account, String clientName) {
    String accountNumber = null;
    String accountType = null;
    double initialAmount = 0d;
    boolean active = false;
    if (account != null) {
      accountNumber = account.getNumber();
      accountType = account.getType();
      initialAmount = account.getInitialAmount();
      active = account.isActive();
    }
    return new BankStatementDto(transaction.getDate(), clientName, accountNumber, accountType, initialAmount, active,
        transaction.getType(), transaction.getAmount(), transaction.getBalance());
  }

}
