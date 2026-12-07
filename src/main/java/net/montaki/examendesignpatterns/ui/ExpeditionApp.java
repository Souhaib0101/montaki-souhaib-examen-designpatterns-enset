package net.montaki.examendesignpatterns.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import net.montaki.examendesignpatterns.aspects.ContexteUtilisateur;
import net.montaki.examendesignpatterns.aspects.Role;
import net.montaki.examendesignpatterns.decorator.ManutentionSpeciale;
import net.montaki.examendesignpatterns.decorator.SuiviRenforce;
import net.montaki.examendesignpatterns.model.Colis;
import net.montaki.examendesignpatterns.model.Expedition;
import net.montaki.examendesignpatterns.model.Site;
import net.montaki.examendesignpatterns.model.*;
import net.montaki.examendesignpatterns.strategy.TarifExpress;
import net.montaki.examendesignpatterns.strategy.TarifStandard;

import java.awt.*;
import java.util.List;
import java.util.Locale;

public class ExpeditionApp extends Application {
    private final TextField reference = new TextField("C-001");
    private final TextField poids = new TextField("2");
    private final ComboBox<Role> role = new ComboBox<>();
    private final ChoixTroncon premier = new ChoixTroncon();
    private final ChoixTroncon second = new ChoixTroncon();
    private final Label etat = new Label("État : Préparation");
    private final Label cout = new Label("Coût : —");
    private final Label message = new Label();
    private final GridPane formulaire = new GridPane();
    private Expedition expedition;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        role.getItems().addAll(Role.values());
        role.setValue(Role.VISITEUR);

        formulaire.setHgap(10);
        formulaire.setVgap(10);
        formulaire.addRow(0, new Label("Référence"), reference);
        formulaire.addRow(1, new Label("Poids (kg)"), poids);
        formulaire.addRow(2, new Label("Casablanca → Rabat (90 km)"), premier.controles());
        formulaire.addRow(3, new Label("Rabat → Kénitra (45 km)"), second.controles());
        Button estimer = new Button("Préparer et estimer");
        estimer.setOnAction(event -> executer(this::preparer));
        formulaire.add(estimer, 1, 4);

        Button expedier = new Button("Expédier");
        expedier.setOnAction(event -> executer(() -> {
            expeditionPreparee().expedier();
            formulaire.setDisable(true);
        }));
        Button livrer = new Button("Confirmer la livraison");
        livrer.setOnAction(event -> executer(() -> expeditionPreparee().confirmerLivraison()));

        message.setWrapText(true);
        VBox contenu = new VBox(12, new HBox(10, new Label("Rôle de démonstration"), role), formulaire,
                etat, cout, new HBox(10, expedier, livrer), message);
        contenu.setPadding(new Insets(16));
        stage.setTitle("Suivi des expéditions");
        stage.setScene(new Scene(contenu));
        stage.show();
    }

    private void preparer() {
        Colis colis = new Colis(reference.getText(), Double.parseDouble(poids.getText().trim().replace(',', '.')));
        Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

        Expedition nouvelle = new Expedition(colis);
        nouvelle.modifierItineraire(List.of(premier.creer(casa, rabat, 90), second.creer(rabat, kenitra, 45)));
        double montant = nouvelle.estimerCout();
        nouvelle.abonner(nouvelEtat -> {
            etat.setText("État : " + nouvelEtat.libelle());
            message.setText("Tableau de bord : passage à « " + nouvelEtat.libelle() + " ».");
        });
        expedition = nouvelle;
        cout.setText(String.format(Locale.FRANCE, "Coût : %.2f DH", montant));
        message.setText("Itinéraire et tarifs du formulaire enregistrés.");
    }

    private Expedition expeditionPreparee() {
        if (expedition == null) {
            throw new IllegalStateException("Préparez d’abord l’expédition.");
        }
        return expedition;
    }

    private void executer(Runnable action) {
        ContexteUtilisateur.definirRole(role.getValue());
        try {
            action.run();
        } catch (NumberFormatException exception) {
            message.setText("Saisissez un poids numérique en kilogrammes.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException exception) {
            message.setText(exception.getMessage());
        } finally {
            ContexteUtilisateur.reinitialiser();
        }
    }

    private static class ChoixTroncon {
        private final ComboBox<String> tarif = new ComboBox<>();
        private final CheckBox suivi = new CheckBox("Suivi +3 DH");
        private final CheckBox manutention = new CheckBox("Manutention +7 DH");

        ChoixTroncon() {
            tarif.getItems().addAll("Standard", "Express");
            tarif.setValue("Standard");
        }

        HBox controles() {
            return new HBox(10, tarif, suivi, manutention);
        }

        Troncon creer(Site depart, Site arrivee, double distance) {
            Troncon troncon = new Troncon(depart, arrivee, distance,
                    "Express".equals(tarif.getValue()) ? new TarifExpress() : new TarifStandard());
            if (suivi.isSelected()) {
                troncon.ajouterOption(SuiviRenforce::new);
            }
            if (manutention.isSelected()) {
                troncon.ajouterOption(ManutentionSpeciale::new);
            }
            return troncon;
        }
    }
}
