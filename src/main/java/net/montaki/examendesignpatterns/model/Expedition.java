package net.montaki.examendesignpatterns.model;

import net.montaki.examendesignpatterns.model.Troncon;
import java.util.List;
import java.util.Objects;

public class Expedition {
    private final Colis colis;
    private List<Troncon> itineraire = List.of();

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
