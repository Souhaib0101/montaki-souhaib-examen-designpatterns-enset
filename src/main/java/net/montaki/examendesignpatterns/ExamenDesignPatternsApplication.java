package net.montaki.examendesignpatterns;


import net.montaki.examendesignpatterns.aspects.*;

import net.montaki.examendesignpatterns.adapter.AncienTarifAdapter;
import net.montaki.examendesignpatterns.decorator.ManutentionSpeciale;
import net.montaki.examendesignpatterns.decorator.SuiviRenforce;
import net.montaki.examendesignpatterns.model.*;
import net.montaki.examendesignpatterns.observer.ObservateurExpedition;
import net.montaki.examendesignpatterns.state.EnPreparation;
import net.montaki.examendesignpatterns.state.EnTransit;
import net.montaki.examendesignpatterns.state.Livree;
import net.montaki.examendesignpatterns.strategy.TarifExpress;
import net.montaki.examendesignpatterns.strategy.TarifStandard;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SpringBootApplication
public class ExamenDesignPatternsApplication {
    public static void main(String[] args) {
        ContexteUtilisateur.definirRole(Role.AGENT);
        try {
            executerScenarios();
        } finally {
            ContexteUtilisateur.reinitialiser();
        }
    }

    private static void executerScenarios() {
        Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
        Expedition expedition = new Expedition(new Colis("C-001", 2));
        List<String> notifications = new ArrayList<>();
        ObservateurExpedition tableauDeBord = etat -> {
            notifications.add("Tableau de bord : " + etat.libelle());
            System.out.println(notifications.getLast());
        };
        ObservateurExpedition informationClient = etat -> {
            notifications.add("Information client : " + etat.libelle());
            System.out.println(notifications.getLast());
        };
        expedition.abonner(tableauDeBord);
        expedition.abonner(informationClient);
        Troncon premier = new Troncon(casa, rabat, 90, new TarifStandard());
        Troncon second = new Troncon(rabat, kenitra, 45, new TarifStandard());
        List<Troncon> trajet = List.of(premier, second);
        verifierRefus(IllegalStateException.class, expedition::estimerCout, "Estimation sans itinéraire");
        verifierRefus(IllegalStateException.class, expedition::expedier, "Expédition sans itinéraire");
        verifier(expedition.getEtat() instanceof EnPreparation, "L’expédition reste en préparation");
        expedition.modifierItineraire(trajet);
        verifier(expedition.getItineraire().equals(trajet), "Deux tronçons ordonnés");
        verifierRefus(IllegalArgumentException.class, () -> new Colis("INVALIDE", 0), "Poids nul");
        verifierRefus(IllegalArgumentException.class, () -> new Troncon(casa, rabat, -1, new TarifStandard()),
                "Distance négative");
        verifierRefus(IllegalArgumentException.class, () -> expedition.modifierItineraire(List.of()), "Itinéraire vide");
        verifierRefus(IllegalArgumentException.class, () -> expedition.modifierItineraire(List.of(second, premier)),
                "Itinéraire discontinu");
        verifier(expedition.getItineraire().equals(trajet), "Itinéraire conservé après un refus");

        verifierMontant(15.20, premier.calculerCout(expedition.getColis()), "Tronçon standard");
        premier.setPolitiqueTarifaire(new TarifExpress());
        verifierMontant(24.80, premier.calculerCout(expedition.getColis()), "Même tronçon en express");
        verifierMontant(36.40, expedition.estimerCout(), "Total express + standard");

        AncienTarifAdapter ancienTarif = new AncienTarifAdapter((poidsGrammes, distanceKm) -> {
            verifier(poidsGrammes == 2001 && distanceKm == 45, "Ancienne API : 2,0006 kg → 2001 g et 45 km");
            return 1234;
        });
        second.setPolitiqueTarifaire(ancienTarif);
        verifierMontant(12.34, second.calculerCout(new Colis("C-002", 2.0006)), "1234 centimes convertis en DH");
        verifierRefus(ArithmeticException.class, () -> ancienTarif.calculerCout(3_000_000, 45),
                "Poids en grammes hors de la capacité de l’ancienne API");
        second.setPolitiqueTarifaire(new TarifStandard());

        premier.ajouterOption(SuiviRenforce::new);
        verifierMontant(39.40, expedition.estimerCout(), "Total avec suivi renforcé");
        premier.ajouterOption(ManutentionSpeciale::new);
        verifierMontant(46.40, expedition.estimerCout(), "Total avec les deux options cumulées");
        verifierMontant(11.60, second.calculerCout(expedition.getColis()), "Second tronçon sans option");
        premier.setPolitiqueTarifaire(new TarifStandard());
        verifierMontant(36.80, expedition.estimerCout(), "Options conservées après remplacement du tarif");

        verifierRefus(IllegalStateException.class, expedition::confirmerLivraison, "Confirmation en préparation");
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        verifierRefus(SecurityException.class, expedition::expedier, "Expédition refusée au visiteur");
        verifier(expedition.getEtat() instanceof EnPreparation, "État inchangé après refus d’expédition");
        verifier(notifications.isEmpty(), "Aucune notification pour les opérations refusées");
        ContexteUtilisateur.definirRole(Role.AGENT);
        expedition.expedier();
        verifier(expedition.getEtat() instanceof EnTransit, "Passage en transit");
        verifier(notifications.equals(List.of("Tableau de bord : En transit", "Information client : En transit")),
                "Les deux abonnés sont notifiés en transit");
        verifierRefus(IllegalStateException.class, expedition::expedier, "Seconde expédition en transit");
        verifierRefus(IllegalStateException.class, () -> expedition.modifierItineraire(List.of(second)),
                "Modification en transit");
        verifier(expedition.getEtat() instanceof EnTransit && expedition.getItineraire().equals(trajet),
                "État et itinéraire conservés en transit");
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        verifierRefus(SecurityException.class, expedition::confirmerLivraison, "Livraison refusée au visiteur");
        verifier(expedition.getEtat() instanceof EnTransit && notifications.size() == 2,
                "État et notifications inchangés après refus de confirmation");
        ContexteUtilisateur.definirRole(Role.AGENT);
        expedition.desabonner(informationClient);
        expedition.confirmerLivraison();
        verifier(expedition.getEtat() instanceof Livree, "Passage à livrée");
        verifierRefus(IllegalStateException.class, expedition::confirmerLivraison, "Seconde confirmation");
        verifier(expedition.getEtat() instanceof Livree, "L’expédition reste livrée");
        verifier(notifications.equals(List.of("Tableau de bord : En transit", "Information client : En transit",
                "Tableau de bord : Livrée")), "Après désabonnement, seul le tableau de bord reçoit la livraison");
    }

    private static void verifierMontant(double attendu, double obtenu, String scenario) {
        verifier(Math.abs(attendu - obtenu) < 1e-9,
                String.format(Locale.ROOT, "%s : %.2f DH (attendu %.2f DH)", scenario, obtenu, attendu));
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
