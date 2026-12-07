package net.montaki.examendesignpatterns.state;

public interface EtatExpedition {
    String libelle();

    default void autoriserModification() {
        throw new IllegalStateException("Modification interdite : " + libelle());
    }

    default EtatExpedition expedier(boolean itineraireValide) {
        throw new IllegalStateException("Expédition interdite : " + libelle());
    }

    default EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("Confirmation interdite : " + libelle());
    }
}
