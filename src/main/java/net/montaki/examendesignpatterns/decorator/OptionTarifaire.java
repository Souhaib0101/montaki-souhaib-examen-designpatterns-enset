package net.montaki.examendesignpatterns.decorator;

import net.montaki.examendesignpatterns.strategy.PolitiqueTarifaire;

import java.util.Objects;

public abstract class OptionTarifaire implements PolitiqueTarifaire {
    private final PolitiqueTarifaire tarifDecore;

    protected OptionTarifaire(PolitiqueTarifaire tarifDecore) {
        this.tarifDecore = Objects.requireNonNull(tarifDecore);
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return tarifDecore.calculerCout(poidsKg, distanceKm);
    }
}