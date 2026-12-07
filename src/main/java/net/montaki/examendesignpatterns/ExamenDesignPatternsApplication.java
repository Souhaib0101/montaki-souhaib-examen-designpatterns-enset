package net.montaki.examendesignpatterns;

import net.montaki.examendesignpatterns.model.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class ExamenDesignPatternsApplication {
    public static void main(String[] args) {
        Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
        Expedition expedition = new Expedition(new Colis("C-001", 2));
        Troncon premier = new Troncon(casa, rabat, 90);
        Troncon second = new Troncon(rabat, kenitra, 45);
        List<Troncon> trajet = List.of(premier, second);
        expedition.modifierItineraire(trajet);
        verifier(expedition.getItineraire().equals(trajet), "Deux tronçons ordonnés");
        verifierRefus(IllegalArgumentException.class, () -> new Colis("INVALIDE", 0), "Poids nul");
        verifierRefus(IllegalArgumentException.class, () -> new Troncon(casa, rabat, -1), "Distance négative");
        verifierRefus(IllegalArgumentException.class, () -> expedition.modifierItineraire(List.of()), "Itinéraire vide");
        verifierRefus(IllegalArgumentException.class, () -> expedition.modifierItineraire(List.of(second, premier)),
                "Itinéraire discontinu");
        verifier(expedition.getItineraire().equals(trajet), "Itinéraire conservé après un refus");
    }

    private static void verifier(boolean condition, String scenario) {
        if (!condition) {
            throw new AssertionError(scenario);
        }
        System.out.println("[OK] " + scenario);
    }

    private static void verifierRefus(Class<? extends RuntimeException> type, Runnable operation, String scenario) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            verifier(type.isInstance(exception), scenario + " : " + exception.getClass().getSimpleName());
            return;
        }
        throw new AssertionError("Opération acceptée : " + scenario);
    }
}
