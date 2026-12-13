package com.projet.textile.entity;

/**
 * Statut global d'une commande. Le detail de chaque etape de fabrication
 * (coupe, couture, finition, controle qualite) est suivi par {@link ProductionStep}.
 */
public enum OrderStatus {
    CREEE,
    EN_PRODUCTION,
    CONTROLE_QUALITE,
    PRETE_A_LIVRER,
    LIVREE,
    ANNULEE
}
