package net.montaki.examendesignpatterns.state;

public class EnPreparation implements EtatExpedition {
    @Override
    public String libelle() {
        return "Préparation";
    }

    @Override
    public void autoriserModification() {
        // La modification est permise dans cet état.
    }

    @Override
    public EtatExpedition expedier(boolean itineraireValide) {
        if (!itineraireValide) {
            throw new IllegalStateException("Aucun itinéraire défini");
        }
        return new EnTransit();
    }
}
