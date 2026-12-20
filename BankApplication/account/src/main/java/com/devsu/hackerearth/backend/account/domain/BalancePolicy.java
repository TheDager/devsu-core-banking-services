package com.devsu.hackerearth.backend.account.domain;

import java.math.BigDecimal;

import com.devsu.hackerearth.backend.account.exception.InsufficientFundsException;

public class BalancePolicy {

  private BalancePolicy(){

  }

  public static double apply(double currentBalance, double amount){
    BigDecimal updated = BigDecimal.valueOf(currentBalance).add(BigDecimal.valueOf(amount));
    if(updated.compareTo(BigDecimal.ZERO) < 0){
      throw new InsufficientFundsException("Saldo no disponible");
    }
    return updated.doubleValue();
  }

}
