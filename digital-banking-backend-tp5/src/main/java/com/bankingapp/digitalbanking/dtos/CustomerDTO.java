package com.bankingapp.digitalbanking.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    private Long id;

    @NotEmpty(message = "Le nom du client est obligatoire")
    private String name;

    @Email(message = "Email invalide")
    @NotEmpty(message = "L'email est obligatoire")
    private String email;
}
