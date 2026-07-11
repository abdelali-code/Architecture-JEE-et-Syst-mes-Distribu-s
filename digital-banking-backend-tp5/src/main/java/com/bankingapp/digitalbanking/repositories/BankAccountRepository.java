package com.bankingapp.digitalbanking.repositories;

import com.bankingapp.digitalbanking.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository sur le type abstrait : Spring Data JPA gère l'héritage
// JOINED de manière transparente (CurrentAccount / SavingAccount inclus).
public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
}
