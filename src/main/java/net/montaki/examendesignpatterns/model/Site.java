package net.montaki.examendesignpatterns.model;

import net.montaki.examendesignpatterns.model.TypeSite;

import java.util.Objects;

public record Site(String code, String nom, TypeSite type) {
    public Site {
        Objects.requireNonNull(code, "Code obligatoire");
        Objects.requireNonNull(nom, "Nom obligatoire");
        Objects.requireNonNull(type, "Type de site obligatoire");
        if (code.isBlank() || nom.isBlank()) {
            throw new IllegalArgumentException("Le code et le nom du site doivent être renseignés");
        }
    }
}
