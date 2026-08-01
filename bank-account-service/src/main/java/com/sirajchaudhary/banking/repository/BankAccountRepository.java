package com.sirajchaudhary.banking.repository;

import com.sirajchaudhary.banking.entity.BankAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccountEntity, Long> {

    Optional<BankAccountEntity> findByAccountNumber(String accountNumber);

    List<BankAccountEntity> findByCustomerId(String customerId);

    List<BankAccountEntity> findByAccountType(String accountType);

    List<BankAccountEntity> findByCustomerIdAndAccountType(
            String customerId,
            String accountType
    );
}