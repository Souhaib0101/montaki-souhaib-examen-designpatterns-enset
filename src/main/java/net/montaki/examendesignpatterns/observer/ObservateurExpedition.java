package net.montaki.examendesignpatterns.observer;

import net.montaki.examendesignpatterns.state.EtatExpedition;

public interface ObservateurExpedition {
    void actualiser(EtatExpedition nouvelEtat);
}
