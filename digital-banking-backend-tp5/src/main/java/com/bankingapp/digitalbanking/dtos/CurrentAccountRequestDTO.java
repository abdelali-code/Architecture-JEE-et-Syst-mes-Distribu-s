package com.bankingapp.digitalbanking.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class CurrentAccountRequestDTO {

    @PositiveOrZero(message = "Le solde initial ne peut pas être négatif")
    private double initialBalance;

    @PositiveOrZero(message = "Le découvert autorisé ne peut pas être négatif")
    private double overDraft;

    @NotNull(message = "L'identifiant du client est obligatoire")
    private Long customerId;
}
