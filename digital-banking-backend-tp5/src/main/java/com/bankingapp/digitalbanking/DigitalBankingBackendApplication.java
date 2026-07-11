package com.bankingapp.digitalbanking;

import com.bankingapp.digitalbanking.entities.*;
import com.bankingapp.digitalbanking.entities.enums.AccountStatus;
import com.bankingapp.digitalbanking.entities.enums.OperationType;
import com.bankingapp.digitalbanking.repositories.AccountOperationRepository;
import com.bankingapp.digitalbanking.repositories.BankAccountRepository;
import com.bankingapp.digitalbanking.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@SpringBootApplication
public class DigitalBankingBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalBankingBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CustomerRepository customerRepository,
                             BankAccountRepository bankAccountRepository,
                             AccountOperationRepository accountOperationRepository) {
        return args -> {
            Stream.of("Ahmed Alami", "Sara Bennani", "Karim Idrissi").forEach(name -> {
                Customer customer = Customer.builder()
                        .name(name)
                        .email(name.toLowerCase().replace(" ", ".") + "@example.com")
                        .build();
                customerRepository.save(customer);
            });

            customerRepository.findAll().forEach(customer -> {
                CurrentAccount currentAccount = CurrentAccount.builder()
                        .id(UUID.randomUUID().toString())
                        .balance(Math.random() * 90000)
                        .createdAt(new Date())
                        .status(AccountStatus.CREATED)
                        .currency("MAD")
                        .overDraft(5000)
                        .customer(customer)
                        .build();

                SavingAccount savingAccount = SavingAccount.builder()
                        .id(UUID.randomUUID().toString())
                        .balance(Math.random() * 90000)
                        .createdAt(new Date())
                        .status(AccountStatus.CREATED)
                        .currency("MAD")
                        .interestRate(3.5)
                        .customer(customer)
                        .build();

                bankAccountRepository.save(currentAccount);
                bankAccountRepository.save(savingAccount);
            });

            bankAccountRepository.findAll().forEach(account -> {
                for (int i = 0; i < 3; i++) {
                    accountOperationRepository.save(AccountOperation.builder()
                            .type(Math.random() > 0.5 ? OperationType.CREDIT : OperationType.DEBIT)
                            .amount(Math.random() * 12000)
                            .operationDate(new Date())
                            .description("Opération de démonstration")
                            .bankAccount(account)
                            .build());
                }
            });

            List<BankAccount> accounts = bankAccountRepository.findAll();
            accounts.forEach(account -> System.out.println(account.getId() + " -> " + account.getBalance()));
        };
    }
}
