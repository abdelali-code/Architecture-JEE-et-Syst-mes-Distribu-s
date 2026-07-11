package com.bankingapp.digitalbanking.entities;

import com.bankingapp.digitalbanking.entities.enums.AccountStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;

/**
 * Classe mère des comptes bancaires. Stratégie d'héritage JOINED :
 * une table "bank_account" pour les champs communs, plus une table
 * dédiée pour chaque sous-type (current_account / saving_account).
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class BankAccount {

    @Id
    private String id; // UUID (généré par le service, pas auto-incrémenté)

    private double balance;

    private Date createdAt;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    private String currency;

    @ManyToOne
    private Customer customer;

    @OneToMany(mappedBy = "bankAccount", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private List<AccountOperation> accountOperations;
}
