package net.montaki.examendesignpatterns.aspects;

import java.util.Objects;

public final class ContexteUtilisateur {
    private static final ThreadLocal<Role> ROLE = ThreadLocal.withInitial(() -> Role.VISITEUR);

    private ContexteUtilisateur() {
    }

    public static Role roleCourant() {
        return ROLE.get();
    }

    public static void definirRole(Role role) {
        ROLE.set(Objects.requireNonNull(role));
    }

    public static void reinitialiser() {
        ROLE.remove();
    }
}