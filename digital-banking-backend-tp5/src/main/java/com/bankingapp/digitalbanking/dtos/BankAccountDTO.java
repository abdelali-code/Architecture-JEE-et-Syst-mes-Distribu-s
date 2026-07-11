package com.bankingapp.digitalbanking.dtos;

import com.bankingapp.digitalbanking.entities.enums.AccountStatus;
import lombok.Data;

import java.util.Date;

/**
 * Classe de base des DTOs de compte. Contrairement à l'entité,
 * on n'utilise pas @Inheritance JPA ici — c'est un simple objet
 * exposé côté API, donc une hiérarchie Java classique suffit.
 */
@Data
public abstract class BankAccountDTO {
    private String id;
    private double balance;
    private Date createdAt;
    private AccountStatus status;
    private String currency;
    private CustomerDTO customerDTO;
}
