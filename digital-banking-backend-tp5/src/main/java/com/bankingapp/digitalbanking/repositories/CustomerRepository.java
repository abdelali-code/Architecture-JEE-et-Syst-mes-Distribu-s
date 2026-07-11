package com.bankingapp.digitalbanking.repositories;

import com.bankingapp.digitalbanking.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Recherche dérivée : clients dont le nom contient un mot-clé
    List<Customer> findByNameContainsIgnoreCase(String keyword);
}
