package net.montaki.examendesignpatterns.model;

import java.util.Objects;

public class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;

    public Troncon(Site depart, Site arrivee, double distanceKm) {
        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive et finie");
        }
        this.distanceKm = distanceKm;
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
}
