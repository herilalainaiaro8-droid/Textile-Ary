package com.projet.textile.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Genere des numeros de commande lisibles du type CMD-20260831-000042.
 * La partie finale est l'identifiant en base : le numero reste donc unique
 * meme apres un redemarrage de l'application (l'ancien compteur en memoire
 * repartait de 1 et produisait des doublons).
 */
public final class OrderNumberGenerator {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private OrderNumberGenerator() {
    }

    public static String fromId(long orderId) {
        return "CMD-" + LocalDate.now().format(FORMAT) + "-" + String.format("%06d", orderId);
    }
}
