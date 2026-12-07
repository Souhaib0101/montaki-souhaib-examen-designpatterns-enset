package net.montaki.examendesignpatterns.decorator;

import net.montaki.examendesignpatterns.strategy.PolitiqueTarifaire;

public class ManutentionSpeciale extends OptionTarifaire {
    public ManutentionSpeciale(PolitiqueTarifaire tarifDecore) {
        super(tarifDecore);
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return super.calculerCout(poidsKg, distanceKm) + 7;
    }
}
