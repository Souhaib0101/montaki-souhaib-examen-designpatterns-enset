package net.montaki.examendesignpatterns.model;

import java.util.Objects;

public record Colis(String reference, double poidsKg) {
    public Colis {
        Objects.requireNonNull(reference, "Référence obligatoire");
        if (reference.isBlank()) {
            throw new IllegalArgumentException("Référence vide");
        }
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif et fini");
        }
    }
}
