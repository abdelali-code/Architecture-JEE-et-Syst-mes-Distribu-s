package com.bankingapp.digitalbanking.services;

import com.bankingapp.digitalbanking.dtos.*;
import com.bankingapp.digitalbanking.entities.*;
import com.bankingapp.digitalbanking.entities.enums.AccountStatus;
import com.bankingapp.digitalbanking.entities.enums.OperationType;
import com.bankingapp.digitalbanking.exceptions.BalanceNotSufficientException;
import com.bankingapp.digitalbanking.exceptions.BankAccountNotFoundException;
import com.bankingapp.digitalbanking.exceptions.CustomerNotFoundException;
import com.bankingapp.digitalbanking.mappers.BankAccountMapperImpl;
import com.bankingapp.digitalbanking.repositories.AccountOperationRepository;
import com.bankingapp.digitalbanking.repositories.BankAccountRepository;
import com.bankingapp.digitalbanking.repositories.CustomerRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class BankAccountServiceImpl implements BankAccountService {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final BankAccountMapperImpl mapper;

    @Override
    public CustomerDTO saveCustomer(CustomerDTO customerDTO) {
        log.info("Enregistrement d'un nouveau client : {}", customerDTO.getName());
        Customer customer = mapper.fromCustomerDTO(customerDTO);
        Customer saved = customerRepository.save(customer);
        return mapper.fromCustomer(saved);
    }

    @Override
    public CustomerDTO updateCustomer(CustomerDTO customerDTO) {
        Customer customer = mapper.fromCustomerDTO(customerDTO);
        Customer saved = customerRepository.save(customer);
        return mapper.fromCustomer(saved);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        customerRepository.deleteById(customerId);
    }

    @Override
    public List<CustomerDTO> listCustomers() {
        return customerRepository.findAll().stream().map(mapper::fromCustomer).collect(Collectors.toList());
    }

    @Override
    public CustomerDTO getCustomer(Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Client introuvable, id=" + customerId));
        return mapper.fromCustomer(customer);
    }

    @Override
    public List<CustomerDTO> searchCustomers(String keyword) {
        return customerRepository.findByNameContainsIgnoreCase(keyword)
                .stream().map(mapper::fromCustomer).collect(Collectors.toList());
    }

    @Override
    public CurrentBankAccountDTO saveCurrentBankAccount(double initialBalance, double overDraft, Long customerId)
            throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Client introuvable, id=" + customerId));

        CurrentAccount account = CurrentAccount.builder()
                .id(UUID.randomUUID().toString())
                .balance(initialBalance)
                .createdAt(new Date())
                .status(AccountStatus.CREATED)
                .currency("MAD")
                .overDraft(overDraft)
                .customer(customer)
                .build();

        BankAccount saved = bankAccountRepository.save(account);
        return mapper.fromCurrentAccount((CurrentAccount) saved);
    }

    @Override
    public SavingBankAccountDTO saveSavingBankAccount(double initialBalance, double interestRate, Long customerId)
            throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Client introuvable, id=" + customerId));

        SavingAccount account = SavingAccount.builder()
                .id(UUID.randomUUID().toString())
                .balance(initialBalance)
                .createdAt(new Date())
                .status(AccountStatus.CREATED)
                .currency("MAD")
                .interestRate(interestRate)
                .customer(customer)
                .build();

        BankAccount saved = bankAccountRepository.save(account);
        return mapper.fromSavingAccount((SavingAccount) saved);
    }

    @Override
    public List<BankAccountDTO> bankAccountList() {
        return bankAccountRepository.findAll().stream().map(mapper::fromBankAccount).collect(Collectors.toList());
    }

    @Override
    public BankAccountDTO getBankAccount(String accountId) throws BankAccountNotFoundException {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("Compte introuvable, id=" + accountId));
        return mapper.fromBankAccount(account);
    }

    @Override
    public void debit(String accountId, double amount, String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("Compte introuvable, id=" + accountId));

        double availableFunds = account.getBalance();
        if (account instanceof CurrentAccount currentAccount) {
            // Le découvert autorisé augmente les fonds disponibles pour un compte courant
            availableFunds += currentAccount.getOverDraft();
        }
        if (availableFunds < amount) {
            throw new BalanceNotSufficientException("Solde insuffisant pour ce débit");
        }

        account.setBalance(account.getBalance() - amount);
        bankAccountRepository.save(account);

        accountOperationRepository.save(AccountOperation.builder()
                .type(OperationType.DEBIT)
                .amount(amount)
                .operationDate(new Date())
                .description(description)
                .bankAccount(account)
                .build());
    }

    @Override
    public void credit(String accountId, double amount, String description) throws BankAccountNotFoundException {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("Compte introuvable, id=" + accountId));

        account.setBalance(account.getBalance() + amount);
        bankAccountRepository.save(account);

        accountOperationRepository.save(AccountOperation.builder()
                .type(OperationType.CREDIT)
                .amount(amount)
                .operationDate(new Date())
                .description(description)
                .bankAccount(account)
                .build());
    }

    @Override
    public void transfer(String accountIdSource, String accountIdDestination, double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        debit(accountIdSource, amount, "Transfert vers " + accountIdDestination);
        credit(accountIdDestination, amount, "Transfert depuis " + accountIdSource);
    }

    @Override
    public List<AccountOperationDTO> accountHistory(String accountId) {
        return accountOperationRepository.findByBankAccountId(accountId)
                .stream().map(mapper::fromAccountOperation).collect(Collectors.toList());
    }

    @Override
    public AccountHistoryDTO getAccountHistory(String accountId, int page, int size)
            throws BankAccountNotFoundException {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("Compte introuvable, id=" + accountId));

        Page<AccountOperation> operations = accountOperationRepository
                .findByBankAccountIdOrderByOperationDateDesc(accountId, PageRequest.of(page, size));

        AccountHistoryDTO history = new AccountHistoryDTO();
        history.setAccountId(account.getId());
        history.setBalance(account.getBalance());
        history.setCurrentPage(page);
        history.setPageSize(size);
        history.setTotalPages(operations.getTotalPages());
        history.setAccountOperationDTOS(
                operations.getContent().stream().map(mapper::fromAccountOperation).collect(Collectors.toList()));
        return history;
    }
}
