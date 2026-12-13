package com.projet.textile.config;

import com.projet.textile.entity.AppUser;
import com.projet.textile.entity.Client;
import com.projet.textile.entity.Product;
import com.projet.textile.entity.Role;
import com.projet.textile.repository.AppUserRepository;
import com.projet.textile.repository.ClientRepository;
import com.projet.textile.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Jeu de donnees de demonstration charge au demarrage si les tables sont vides :
 * comptes utilisateurs (un par role), clients et produits. Permet de tester l'API et
 * l'interface Thymeleaf immediatement.
 *
 * Comptes de demonstration (mot de passe = "<role>123") : admin, manager, operator, user.
 * A changer ou supprimer en production (menu Administration > Utilisateurs).
 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedDemoData(ClientRepository clientRepository,
                                          ProductRepository productRepository,
                                          AppUserRepository userRepository,
                                          PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new AppUser("admin", passwordEncoder.encode("admin123"), Role.ADMIN, true));
                userRepository.save(new AppUser("manager", passwordEncoder.encode("manager123"), Role.MANAGER, true));
                userRepository.save(new AppUser("operator", passwordEncoder.encode("operator123"), Role.OPERATOR, true));
                userRepository.save(new AppUser("user", passwordEncoder.encode("user123"), Role.USER, true));
            }
            if (clientRepository.count() == 0) {
                clientRepository.save(new Client(null, "Rasoamanana Textiles", "contact@rasoamanana.mg", "0341234567", "Antananarivo"));
                clientRepository.save(new Client(null, "Boutique Hasina", "hasina@boutique.mg", "0331234567", "Antsirabe"));
                clientRepository.save(new Client(null, "Export Vestimalagasy", "export@vestimalagasy.mg", "0381234567", "Toamasina"));
            }
            if (productRepository.count() == 0) {
                productRepository.save(new Product(null, "CH-001", "Chemise homme manches longues", "Coton", 18000.0));
                productRepository.save(new Product(null, "TS-002", "T-shirt col rond", "Jersey coton", 9000.0));
                productRepository.save(new Product(null, "PT-003", "Pantalon toile", "Toile lourde", 25000.0));
            }
        };
    }
}
