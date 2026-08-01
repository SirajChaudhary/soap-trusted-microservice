package com.sirajchaudhary.banking.service;

import com.sirajchaudhary.banking.account.*;
import com.sirajchaudhary.banking.entity.BankAccountEntity;
import com.sirajchaudhary.banking.mapper.BankAccountMapper;
import com.sirajchaudhary.banking.repository.BankAccountRepository;
import jakarta.jws.WebService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@WebService(
        serviceName = "BankAccountService",
        portName = "BankAccountPort",
        targetNamespace = "http://www.sirajchaudhary.com/banking/account",
        endpointInterface = "com.sirajchaudhary.banking.account.BankAccountPortType"
)
public class BankAccountServiceImpl implements BankAccountPortType {

    private final BankAccountRepository bankAccountRepository;
    private final BankAccountMapper bankAccountMapper;

    @Override
    public CreateAccountResponse createAccount(CreateAccountRequest request) {

        BankAccountEntity entity = BankAccountEntity.builder()
                .accountNumber(generateAccountNumber())
                .customerId(request.getAccountHolder().getCustomerId())
                .firstName(request.getAccountHolder().getFirstName())
                .lastName(request.getAccountHolder().getLastName())
                .accountType(request.getAccountType().value())
                .balance(request.getInitialDeposit())
                .currency(request.getCurrency())
                .status(AccountStatus.ACTIVE.value())
                .build();

        BankAccountEntity savedAccount = bankAccountRepository.save(entity);

        CreateAccountResponse response = new CreateAccountResponse();
        response.setAccount(bankAccountMapper.toSoapModel(savedAccount));

        return response;
    }

    @Override
    public GetAccountResponse getAccount(GetAccountRequest request)
            throws AccountNotFoundFault_Exception {

        BankAccountEntity entity = bankAccountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> accountNotFound(request.getAccountNumber()));

        GetAccountResponse response = new GetAccountResponse();
        response.setAccount(bankAccountMapper.toSoapModel(entity));

        return response;
    }

    @Override
    public UpdateAccountResponse updateAccount(UpdateAccountRequest request)
            throws AccountNotFoundFault_Exception {

        BankAccountEntity entity = bankAccountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> accountNotFound(request.getAccountNumber()));

        entity.setCustomerId(request.getAccountHolder().getCustomerId());
        entity.setFirstName(request.getAccountHolder().getFirstName());
        entity.setLastName(request.getAccountHolder().getLastName());
        entity.setAccountType(request.getAccountType().value());

        BankAccountEntity updatedAccount = bankAccountRepository.save(entity);

        UpdateAccountResponse response = new UpdateAccountResponse();
        response.setAccount(bankAccountMapper.toSoapModel(updatedAccount));

        return response;
    }

    @Override
    public CloseAccountResponse closeAccount(CloseAccountRequest request)
            throws AccountNotFoundFault_Exception {

        BankAccountEntity entity = bankAccountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> accountNotFound(request.getAccountNumber()));

        entity.setStatus(AccountStatus.CLOSED.value());

        bankAccountRepository.save(entity);

        CloseAccountResponse response = new CloseAccountResponse();
        response.setSuccess(true);
        response.setMessage("Account closed successfully");

        return response;
    }

    @Override
    public SearchAccountsResponse searchAccounts(SearchAccountsRequest request) {

        String customerId = request.getCustomerId();
        AccountType accountType = request.getAccountType();

        List<BankAccountEntity> accounts;

        if (customerId != null && accountType != null) {
            accounts = bankAccountRepository.findByCustomerIdAndAccountType(
                    customerId,
                    accountType.value()
            );
        } else if (customerId != null) {
            accounts = bankAccountRepository.findByCustomerId(customerId);
        } else if (accountType != null) {
            accounts = bankAccountRepository.findByAccountType(accountType.value());
        } else {
            accounts = bankAccountRepository.findAll();
        }

        SearchAccountsResponse response = new SearchAccountsResponse();

        accounts.stream()
                .map(bankAccountMapper::toSoapModel)
                .forEach(response.getAccount()::add);

        return response;
    }

    @Override
    public GetAccountBalanceResponse getAccountBalance(GetAccountBalanceRequest request)
            throws AccountNotFoundFault_Exception {

        BankAccountEntity entity = bankAccountRepository
                .findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> accountNotFound(request.getAccountNumber()));

        GetAccountBalanceResponse response = new GetAccountBalanceResponse();
        response.setAccountNumber(entity.getAccountNumber());
        response.setBalance(entity.getBalance());
        response.setCurrency(entity.getCurrency());

        return response;
    }

    private AccountNotFoundFault_Exception accountNotFound(String accountNumber) {

        AccountNotFoundFault fault = new AccountNotFoundFault();
        fault.setErrorCode("ACCOUNT_NOT_FOUND");
        fault.setMessage("Bank account not found");
        fault.setAccountNumber(accountNumber);

        return new AccountNotFoundFault_Exception(
                "Bank account not found: " + accountNumber,
                fault
        );
    }

    private String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}