package com.projet.textile.util;

import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.ProductionStep;
import com.projet.textile.entity.QualityStatus;
import com.projet.textile.entity.StepStatus;
import com.projet.textile.entity.StepType;

import java.time.LocalDate;

/**
 * Calcule la date de livraison previsionnelle d'une commande a partir de l'etat reel
 * de la production : etapes terminees ignorees, etape en cours = sa date de fin prevue
 * (ou aujourd'hui si elle est deja depassee), etapes restantes = duree standard
 * ({@link StepDurationPolicy}) ajoutee a la suite.
 *
 * Permet d'identifier les commandes "susceptibles d'etre livrees en retard" avant que
 * la date prevue ne soit depassee.
 */
public final class DeliveryForecast {

    private DeliveryForecast() {
    }

    public static LocalDate estimate(Order order, LocalDate today) {
        if (order.getStatut() == OrderStatus.LIVREE) {
            return order.getDateLivraisonReelle() != null ? order.getDateLivraisonReelle() : today;
        }
        if (order.getStatut() == OrderStatus.ANNULEE) {
            return null;
        }
        // Non conforme : il faudra refaire la finition puis repasser le controle qualite.
        if (order.getStatusQualite() == QualityStatus.NON_CONFORME) {
            return today.plusDays(StepDurationPolicy.dureePrevueJours(StepType.FINITION)
                    + StepDurationPolicy.dureePrevueJours(StepType.CONTROLE_QUALITE));
        }
        LocalDate cursor = today;
        if (order.getSteps() == null) {
            return cursor;
        }
        for (ProductionStep step : order.getSteps()) {
            if (step.getStepStatus() == StepStatus.TERMINEE) {
                continue;
            }
            long duree = StepDurationPolicy.dureePrevueJours(step.getStepType());
            if (step.getStepStatus() == StepStatus.EN_COURS && step.getDateFinPrevue() != null) {
                LocalDate fin = step.getDateFinPrevue().toLocalDate();
                if (fin.isAfter(cursor)) {
                    cursor = fin;
                }
            } else {
                cursor = cursor.plusDays(duree);
            }
        }
        return cursor;
    }
}
