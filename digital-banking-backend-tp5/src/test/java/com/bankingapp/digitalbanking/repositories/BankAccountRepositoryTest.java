package com.bankingapp.digitalbanking.repositories;

import com.bankingapp.digitalbanking.entities.*;
import com.bankingapp.digitalbanking.entities.enums.AccountStatus;
import com.bankingapp.digitalbanking.entities.enums.OperationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BankAccountRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private AccountOperationRepository accountOperationRepository;

    @Test
    void shouldSaveCustomer() {
        Customer customer = customerRepository.save(
                Customer.builder().name("Ahmed Alami").email("ahmed@example.com").build());

        assertThat(customer.getId()).isNotNull();
    }

    @Test
    void shouldSaveCurrentAccountLinkedToCustomer() {
        Customer customer = customerRepository.save(
                Customer.builder().name("Sara Bennani").email("sara@example.com").build());

        CurrentAccount account = CurrentAccount.builder()
                .id(UUID.randomUUID().toString())
                .balance(5000)
                .createdAt(new Date())
                .status(AccountStatus.CREATED)
                .currency("MAD")
                .overDraft(1000)
                .customer(customer)
                .build();

        BankAccount saved = bankAccountRepository.save(account);

        assertThat(saved.getId()).isNotNull();
        assertThat(bankAccountRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void shouldSaveSavingAccount() {
        Customer customer = customerRepository.save(
                Customer.builder().name("Karim Idrissi").email("karim@example.com").build());

        SavingAccount account = SavingAccount.builder()
                .id(UUID.randomUUID().toString())
                .balance(20000)
                .createdAt(new Date())
                .status(AccountStatus.ACTIVATED)
                .currency("MAD")
                .interestRate(3.5)
                .customer(customer)
                .build();

        BankAccount saved = bankAccountRepository.save(account);

        assertThat(saved).isInstanceOf(SavingAccount.class);
        assertThat(((SavingAccount) saved).getInterestRate()).isEqualTo(3.5);
    }

    @Test
    void shouldRecordAccountOperationsAndFetchHistory() {
        Customer customer = customerRepository.save(
                Customer.builder().name("Nadia Fassi").email("nadia@example.com").build());

        BankAccount account = bankAccountRepository.save(CurrentAccount.builder()
                .id(UUID.randomUUID().toString())
                .balance(1000)
                .createdAt(new Date())
                .status(AccountStatus.ACTIVATED)
                .currency("MAD")
                .overDraft(500)
                .customer(customer)
                .build());

        accountOperationRepository.save(AccountOperation.builder()
                .type(OperationType.CREDIT)
                .amount(300)
                .operationDate(new Date())
                .description("Dépôt")
                .bankAccount(account)
                .build());

        accountOperationRepository.save(AccountOperation.builder()
                .type(OperationType.DEBIT)
                .amount(100)
                .operationDate(new Date())
                .description("Retrait")
                .bankAccount(account)
                .build());

        List<AccountOperation> history = accountOperationRepository.findByBankAccountId(account.getId());

        assertThat(history).hasSize(2);
    }
}
