package com.bankingapp.digitalbanking.web;

import com.bankingapp.digitalbanking.dtos.*;
import com.bankingapp.digitalbanking.exceptions.BalanceNotSufficientException;
import com.bankingapp.digitalbanking.exceptions.BankAccountNotFoundException;
import com.bankingapp.digitalbanking.exceptions.CustomerNotFoundException;
import com.bankingapp.digitalbanking.services.BankAccountService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
@CrossOrigin("*")
public class BankAccountRestController {

    private final BankAccountService bankAccountService;

    @GetMapping
    public List<BankAccountDTO> listAccounts() {
        return bankAccountService.bankAccountList();
    }

    @GetMapping("/{accountId}")
    public BankAccountDTO getBankAccount(@PathVariable String accountId) throws BankAccountNotFoundException {
        return bankAccountService.getBankAccount(accountId);
    }

    @PostMapping("/current")
    public CurrentBankAccountDTO createCurrentAccount(@RequestBody @Valid CurrentAccountRequestDTO request)
            throws CustomerNotFoundException {
        return bankAccountService.saveCurrentBankAccount(
                request.getInitialBalance(), request.getOverDraft(), request.getCustomerId());
    }

    @PostMapping("/saving")
    public SavingBankAccountDTO createSavingAccount(@RequestBody @Valid SavingAccountRequestDTO request)
            throws CustomerNotFoundException {
        return bankAccountService.saveSavingBankAccount(
                request.getInitialBalance(), request.getInterestRate(), request.getCustomerId());
    }

    @GetMapping("/{accountId}/operations")
    public List<AccountOperationDTO> accountHistory(@PathVariable String accountId) {
        return bankAccountService.accountHistory(accountId);
    }

    @GetMapping("/{accountId}/pageOperations")
    public AccountHistoryDTO accountHistoryPaged(
            @PathVariable String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) throws BankAccountNotFoundException {
        return bankAccountService.getAccountHistory(accountId, page, size);
    }

    @PostMapping("/debit")
    public void debit(@RequestBody @Valid CreditDebitDTO request)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        bankAccountService.debit(request.getAccountId(), request.getAmount(), request.getDescription());
    }

    @PostMapping("/credit")
    public void credit(@RequestBody @Valid CreditDebitDTO request) throws BankAccountNotFoundException {
        bankAccountService.credit(request.getAccountId(), request.getAmount(), request.getDescription());
    }

    @PostMapping("/transfer")
    public void transfer(@RequestBody @Valid TransferRequestDTO request)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        bankAccountService.transfer(request.getAccountSource(), request.getAccountDestination(), request.getAmount());
    }
}
