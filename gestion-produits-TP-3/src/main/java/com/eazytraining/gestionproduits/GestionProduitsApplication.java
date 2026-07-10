package com.eazytraining.gestionproduits;

import com.eazytraining.gestionproduits.entities.Product;
import com.eazytraining.gestionproduits.repositories.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GestionProduitsApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionProduitsApplication.class, args);
    }

    // Jeu de données de démonstration, injecté au démarrage (utile avec H2 en mémoire)
    @Bean
    CommandLineRunner start(ProductRepository productRepository) {
        return args -> {
            productRepository.save(Product.builder()
                    .name("Ordinateur portable")
                    .price(8500.0)
                    .quantity(12)
                    .build());
            productRepository.save(Product.builder()
                    .name("Clavier mécanique")
                    .price(450.0)
                    .quantity(35)
                    .build());
            productRepository.save(Product.builder()
                    .name("Souris sans fil")
                    .price(150.0)
                    .quantity(80)
                    .build());
            productRepository.save(Product.builder()
                    .name("Écran 24 pouces")
                    .price(1200.0)
                    .quantity(20)
                    .build());
            productRepository.save(Product.builder()
                    .name("Imprimante laser")
                    .price(2200.0)
                    .quantity(7)
                    .build());

            productRepository.findAll().forEach(p -> System.out.println(p.toString()));
        };
    }
}
