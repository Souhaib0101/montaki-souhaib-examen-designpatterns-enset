package net.montaki.examendesignpatterns.model;

import net.montaki.examendesignpatterns.strategy.PolitiqueTarifaire;

import java.util.Objects;
import java.util.function.UnaryOperator;


public class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politiqueTarifaire;
    private PolitiqueTarifaire tarifAvecOptions = this::calculerTarifDeBase;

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

    public void ajouterOption(UnaryOperator<PolitiqueTarifaire> decorer) {
        tarifAvecOptions = Objects.requireNonNull(decorer.apply(tarifAvecOptions));
    }

    public double calculerCout(Colis colis) {
        return tarifAvecOptions.calculerCout(colis.poidsKg(), distanceKm);
    }

    private double calculerTarifDeBase(double poidsKg, double distanceKm) {
        return politiqueTarifaire.calculerCout(poidsKg, distanceKm);
    }
}
