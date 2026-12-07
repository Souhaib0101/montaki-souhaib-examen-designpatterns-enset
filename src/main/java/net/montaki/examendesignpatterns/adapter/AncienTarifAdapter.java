package net.montaki.examendesignpatterns.adapter;

import net.montaki.examendesignpatterns.legacy.AncienCalculateur;
import net.montaki.examendesignpatterns.strategy.PolitiqueTarifaire;

import java.util.Objects;

public class AncienTarifAdapter implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AncienTarifAdapter(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = Objects.requireNonNull(ancienCalculateur);
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        int poidsGrammes = Math.toIntExact(Math.round(poidsKg * 1000));
        return ancienCalculateur.prixCentimes(poidsGrammes, distanceKm) / 100.0;
    }
}
