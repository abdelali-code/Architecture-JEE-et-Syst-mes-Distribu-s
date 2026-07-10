package com.eazytraining.gestionproduits.web;

import com.eazytraining.gestionproduits.entities.Product;
import com.eazytraining.gestionproduits.repositories.ProductRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/user")
@AllArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    // Étape 6 : afficher la liste des produits (avec pagination)
    // Étape 8 : recherche des produits par mot-clé, toujours paginée
    @GetMapping("/index")
    public String index(Model model,
                         @RequestParam(name = "page", defaultValue = "0") int page,
                         @RequestParam(name = "size", defaultValue = "5") int size,
                         @RequestParam(name = "keyword", defaultValue = "") String keyword) {

        Page<Product> productPage = productRepository.findByNameContainsIgnoreCase(
                keyword, PageRequest.of(page, size));

        model.addAttribute("productPage", productPage);
        model.addAttribute("pages", new int[productPage.getTotalPages()]);
        model.addAttribute("currentPage", page);
        model.addAttribute("keyword", keyword);
        return "products/index";
    }

    // Étape 6 : supprimer un produit
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                          @RequestParam(name = "page", defaultValue = "0") int page,
                          @RequestParam(name = "keyword", defaultValue = "") String keyword) {
        productRepository.deleteById(id);
        return "redirect:/user/index?page=" + page + "&keyword=" + keyword;
    }

    // Étape 6 : afficher le formulaire d'ajout
    @GetMapping("/formProduct")
    public String formProduct(Model model) {
        model.addAttribute("product", new Product());
        return "products/formProduct";
    }

    // Étape 8 : afficher le formulaire d'édition (pré-rempli)
    @GetMapping("/editProduct/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable id=" + id));
        model.addAttribute("product", product);
        return "products/formProduct";
    }

    // Étape 6 : saisir et ajouter un produit avec validation
    // Étape 8 : le même endpoint gère aussi la mise à jour (si un id est présent)
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("product") Product product,
                        BindingResult bindingResult,
                        Model model) {
        if (bindingResult.hasErrors()) {
            return "products/formProduct";
        }
        productRepository.save(product);
        return "redirect:/user/index";
    }
}
