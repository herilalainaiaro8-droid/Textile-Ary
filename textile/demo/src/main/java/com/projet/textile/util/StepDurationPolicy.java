package com.projet.textile.util;

import com.projet.textile.entity.StepType;

/**
 * Duree standard (en jours ouvres approximatifs) allouee a chaque etape de
 * production. Utilise pour calculer automatiquement la date de fin prevue
 * d'une etape lorsqu'elle demarre, et donc pour detecter les retards.
 */
public final class StepDurationPolicy {

    private StepDurationPolicy() {
    }

    public static long dureePrevueJours(StepType stepType) {
        return switch (stepType) {
            case COUPE -> 2L;
            case COUTURE -> 4L;
            case FINITION -> 2L;
            case CONTROLE_QUALITE -> 1L;
        };
    }
}
