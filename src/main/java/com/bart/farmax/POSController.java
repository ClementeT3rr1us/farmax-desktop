package com.bart.farmax;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.TilePane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.bootstrapicons.BootstrapIcons;
import org.kordamp.ikonli.javafx.FontIcon;

import java.awt.*;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

import static javafx.stage.Modality.APPLICATION_MODAL;


public class POSController implements Initializable {

    @FXML
    TextField txtSearch;
    @FXML
    Label lblSearchIcon;

    @FXML
    private Button btnHome;

    @FXML
    private TilePane tilePane;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadIcons();

        tilePane.setPadding(new Insets(10));


        List<String[]> produtos = Arrays.asList(new String[]{"Paracetamol 500g", "200", "/imgs/paracetamol-comprimido.jpg"},
                new String[]{"Diclofenac Injetável", "600", "/imgs/diclofenac-ampola.jpg"},
                new String[]{"Diclofenac", "300", "/imgs/diclofenac-comprimido.jpeg"},
                new String[]{"Metronidazol 250g", "350", "/imgs/metro-comprimido.jpg"},
                new String[]{"Metronidazol Soro", "700", "/imgs/metro-soro.jpg"},
                new String[]{"Amoxicilina 500g ", "350", "/imgs/amoxicilina-capsulas.png"},
                new String[]{"Alcool", "1000", "/imgs/alcool.png"},
                new String[]{"Betadine", "1500", "/imgs/betadine.jpg"},
                new String[]{"Salbutamol injetável", "350", "/imgs/salbutamol-ampola.png"},
                new String[]{"Salbutamol Aerosol", "5000", "/imgs/salbutamol-aerosol.jpg"},
                new String[]{"Salbutamol comprimido", "400", "/imgs/salbutamol-comprimido.jpg"},
                new String[]{"Salbutamol xarope", "800", "/imgs/salbutamol-xarope.png"});


        for (String[] p : produtos) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("pos-card-product.fxml"));
                Pane card = loader.load();
                POSCardProductController controller = loader.getController();
                controller.setData(p[0], p[1], p[2]);
                tilePane.getChildren().add(card);
                TilePane.setMargin(card, new Insets(10));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void loadIcons() {
        lblSearchIcon.setGraphic(new FontIcon(BootstrapIcons.SEARCH));
    }

    public void goBack() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("home-view.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Tela Home");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
        stage.setScene(new Scene(root));
        stage.show();
        stage.setResizable(false);
        Stage stage1 = (Stage) btnHome.getScene().getWindow();
        stage1.close();
    }

    public void loadSale() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("pos-modal.fxml"));
            Parent modalRoot = fxmlLoader.load();
            Stage modalStage = new Stage();
            modalRoot.requestFocus();
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("Finalizar Venda");
            Scene modalScene = new Scene(modalRoot);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
