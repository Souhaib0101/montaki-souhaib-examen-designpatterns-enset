package net.montaki.examendesignpatterns.model;

import net.montaki.examendesignpatterns.model.Troncon;
import net.montaki.examendesignpatterns.observer.ObservateurExpedition;
import net.montaki.examendesignpatterns.state.EnPreparation;
import net.montaki.examendesignpatterns.state.EtatExpedition;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Expedition {
    private final Colis colis;
    private List<Troncon> itineraire = List.of();
    private EtatExpedition etat = new EnPreparation();
    private final Set<ObservateurExpedition> observateurs = new LinkedHashSet<>();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis);
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return itineraire;
    }

    public void modifierItineraire(List<Troncon> troncons) {
        etat.autoriserModification();
        List<Troncon> nouvelItineraire = List.copyOf(troncons);
        if (nouvelItineraire.isEmpty()) {
            throw new IllegalArgumentException("L’itinéraire doit contenir au moins un tronçon");
        }
        for (int i = 1; i < nouvelItineraire.size(); i++) {
            Site arrivee = nouvelItineraire.get(i - 1).getArrivee();
            Site depart = nouvelItineraire.get(i).getDepart();
            if (!arrivee.code().equals(depart.code())) {
                throw new IllegalArgumentException("Itinéraire discontinu au tronçon " + (i + 1));
            }
        }
        itineraire = nouvelItineraire;
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public void expedier() {
        changerEtat(etat.expedier(!itineraire.isEmpty()));
    }

    public void confirmerLivraison() {
        changerEtat(etat.confirmerLivraison());
    }

    public void abonner(ObservateurExpedition observateur) {
        observateurs.add(Objects.requireNonNull(observateur));
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    private void changerEtat(EtatExpedition nouvelEtat) {
        etat = nouvelEtat;
        for (ObservateurExpedition observateur : List.copyOf(observateurs)) {
            try {
                observateur.actualiser(nouvelEtat);
            } catch (RuntimeException exception) {
                System.err.println("Échec d’une notification : " + exception.getMessage());
            }
        }
    }

    public double estimerCout() {
        verifierItineraire();
        double total = 0;
        for (Troncon troncon : itineraire) {
            total += troncon.calculerCout(colis);
        }
        return total;
    }

    private void verifierItineraire() {
        if (itineraire.isEmpty()) {
            throw new IllegalStateException("Aucun itinéraire défini");
        }
    }
}