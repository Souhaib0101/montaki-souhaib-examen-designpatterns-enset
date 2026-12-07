package net.montaki.examendesignpatterns.model;

import net.montaki.examendesignpatterns.strategy.PolitiqueTarifaire;

import java.util.Objects;


public class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politiqueTarifaire;

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politiqueTarifaire) {
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive et finie");
        }
        this.distanceKm = distanceKm;
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire);
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire);
    }

    public double calculerCout(Colis colis) {
        return politiqueTarifaire.calculerCout(colis.poidsKg(), distanceKm);
    }
}
