package com.ram.fintech.platform.account;
public class AccountNotFoundException extends RuntimeException {
 public AccountNotFoundException(Long id){super("Account not found: "+id);}
}
