package com.sirajchaudhary.banking.mapper;

import com.sirajchaudhary.banking.account.AccountHolder;
import com.sirajchaudhary.banking.account.AccountStatus;
import com.sirajchaudhary.banking.account.AccountType;
import com.sirajchaudhary.banking.account.BankAccount;
import com.sirajchaudhary.banking.entity.BankAccountEntity;
import org.springframework.stereotype.Component;

@Component
public class BankAccountMapper {

    public BankAccount toSoapModel(BankAccountEntity entity) {

        AccountHolder accountHolder = new AccountHolder();
        accountHolder.setCustomerId(entity.getCustomerId());
        accountHolder.setFirstName(entity.getFirstName());
        accountHolder.setLastName(entity.getLastName());

        BankAccount account = new BankAccount();
        account.setAccountNumber(entity.getAccountNumber());
        account.setAccountHolder(accountHolder);
        account.setAccountType(AccountType.fromValue(entity.getAccountType()));
        account.setBalance(entity.getBalance());
        account.setCurrency(entity.getCurrency());
        account.setStatus(AccountStatus.fromValue(entity.getStatus()));

        return account;
    }
}