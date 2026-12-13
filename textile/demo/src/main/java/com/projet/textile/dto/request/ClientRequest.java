package com.projet.textile.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO de creation / mise a jour d'un client (jamais l'entite JPA n'est exposee). */
public class ClientRequest {

    @NotBlank(message = "Le nom du client est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caracteres")
    private String nom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le telephone est obligatoire")
    @Pattern(regexp = "^(0|\\+261)(32|33|34|37|38)\\d{7}$", message = "Numero de telephone malgache invalide")
    private String telephone;

    @Size(max = 255, message = "L'adresse ne peut pas depasser 255 caracteres")
    private String adresse;

    public ClientRequest() {}
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}
