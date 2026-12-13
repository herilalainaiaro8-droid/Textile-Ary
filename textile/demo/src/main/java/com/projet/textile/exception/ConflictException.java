package com.projet.textile.exception;

/** Levee lorsqu'une operation entre en conflit avec l'etat actuel des donnees (ex: doublon). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
