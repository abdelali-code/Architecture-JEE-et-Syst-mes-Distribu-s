package com.bankingapp.digitalbanking.mappers;

import com.bankingapp.digitalbanking.dtos.*;
import com.bankingapp.digitalbanking.entities.*;
import org.springframework.stereotype.Service;

/**
 * Mapping manuel entité <-> DTO (alternative simple à ModelMapper/MapStruct,
 * suffisant pour la taille de ce projet et plus facile à suivre/débugger).
 */
@Service
public class BankAccountMapperImpl {

    public CustomerDTO fromCustomer(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        return dto;
    }

    public Customer fromCustomerDTO(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setId(dto.getId());
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        return customer;
    }

    public CurrentBankAccountDTO fromCurrentAccount(CurrentAccount account) {
        CurrentBankAccountDTO dto = new CurrentBankAccountDTO();
        dto.setId(account.getId());
        dto.setBalance(account.getBalance());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setStatus(account.getStatus());
        dto.setCurrency(account.getCurrency());
        dto.setOverDraft(account.getOverDraft());
        if (account.getCustomer() != null) {
            dto.setCustomerDTO(fromCustomer(account.getCustomer()));
        }
        return dto;
    }

    public SavingBankAccountDTO fromSavingAccount(SavingAccount account) {
        SavingBankAccountDTO dto = new SavingBankAccountDTO();
        dto.setId(account.getId());
        dto.setBalance(account.getBalance());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setStatus(account.getStatus());
        dto.setCurrency(account.getCurrency());
        dto.setInterestRate(account.getInterestRate());
        if (account.getCustomer() != null) {
            dto.setCustomerDTO(fromCustomer(account.getCustomer()));
        }
        return dto;
    }

    // Dispatch polymorphique : renvoie le bon sous-type de DTO selon le type réel de l'entité
    public BankAccountDTO fromBankAccount(BankAccount account) {
        if (account instanceof CurrentAccount currentAccount) {
            return fromCurrentAccount(currentAccount);
        } else if (account instanceof SavingAccount savingAccount) {
            return fromSavingAccount(savingAccount);
        }
        throw new IllegalArgumentException("Type de compte non pris en charge : " + account.getClass());
    }

    public AccountOperationDTO fromAccountOperation(AccountOperation operation) {
        AccountOperationDTO dto = new AccountOperationDTO();
        dto.setId(operation.getId());
        dto.setOperationDate(operation.getOperationDate());
        dto.setAmount(operation.getAmount());
        dto.setType(operation.getType());
        dto.setDescription(operation.getDescription());
        return dto;
    }
}
