package net.montaki.examendesignpatterns.state;

public class EnTransit implements EtatExpedition {
    @Override
    public String libelle() {
        return "En transit";
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        return new Livree();
    }
}
