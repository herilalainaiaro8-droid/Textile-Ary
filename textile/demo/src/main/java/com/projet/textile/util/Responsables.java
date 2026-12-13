package com.projet.textile.util;

import java.util.List;

/**
 * Liste des responsables d'atelier pouvant etre selectionnes lors de la
 * validation d'une etape de production (formulaire Thymeleaf). En l'absence
 * d'une gestion dediee des employes, cette liste centralise les noms
 * proposes dans le menu deroulant "Responsable".
 */
public final class Responsables {

    public static final List<String> NOMS = List.of(
            "Rakoto Jean",
            "Rasoanirina Vola",
            "Andriamampianina Tojo",
            "Ravaka Miora",
            "Randria Fy",
            "Hasina Andriatsileo"
    );

    private Responsables() {}
}
