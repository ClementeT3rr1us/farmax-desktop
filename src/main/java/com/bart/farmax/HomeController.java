package com.bart.farmax;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.kordamp.ikonli.bootstrapicons.BootstrapIcons;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HomeController implements Initializable {

    @FXML
    private BarChart<String, Number> barChart;

    @FXML
    private PieChart pieChart;

    @FXML
    private Button btnProduct, btnSale, btnClient, btnPOS, btnStock, btnFinance, btnRepport, btnCategory, btnNotification, btnWorker, btnReceipt, btnSetting, btnPrescription;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        loadIcons();

        XYChart.Series<String, Number> series1 = new XYChart.Series<>();

        series1.setName("Dados da semana");

        XYChart.Data<String, Number> produtoA = new XYChart.Data<>("Produtos", 150);
        XYChart.Data<String, Number> produtoB = new XYChart.Data<>("Vendas", 120);
        XYChart.Data<String, Number> produtoC = new XYChart.Data<>("Clientes", 140);
        XYChart.Data<String, Number> produtoD = new XYChart.Data<>("Compras", 110);
        XYChart.Data<String, Number> produtoE = new XYChart.Data<>("Prescrições", 130);

        series1.getData().addAll(produtoA, produtoB, produtoC, produtoD, produtoE);


        barChart.getData().add(series1);

        barChart.applyCss();
        barChart.layout();

        produtoA.getNode().setStyle("-fx-bar-fill:palevioletred;");
        produtoB.getNode().setStyle("-fx-bar-fill:#1878be;");
        produtoC.getNode().setStyle("-fx-bar-fill:#47b867;");
        produtoD.getNode().setStyle("-fx-bar-fill:#929292;");

        PieChart.Data produtos2 = new PieChart.Data("Produtos", 150);
        PieChart.Data compras2 = new PieChart.Data("Compras", 120);
        PieChart.Data clientes2 = new PieChart.Data("Clientes", 140);
        PieChart.Data vendas2 = new PieChart.Data("Vendas", 110);
        PieChart.Data prescricoes2 = new PieChart.Data("Prescrições", 130);

        pieChart.getData().addAll(produtos2, compras2, clientes2, vendas2, prescricoes2);

        pieChart.applyCss();
        pieChart.layout();

        produtos2.getNode().setStyle("-fx-bar-fill:rgb(216, 112, 147);");
        compras2.getNode().setStyle("-fx-bar-fill:#1878be;");
        clientes2.getNode().setStyle("-fx-bar-fill:#47b867;");
        prescricoes2.getNode().setStyle("-fx-bar-fill:#47b867;");
        vendas2.getNode().setStyle("-fx-bar-fill:#929292;");

    }

    public void openProduct() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("product-view.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Tela Produtos (Stock)");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
        stage.setScene(new Scene(root));
        stage.show();
//        stage.setResizable(false);
        Stage stage1 = (Stage) btnProduct.getScene().getWindow();
        stage1.close();
    }

    public void openClientScreen() throws IOException{
        Parent root = FXMLLoader.load(getClass().getResource("client-view.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Tela de Clientes");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
        stage.setScene(new Scene(root));
        stage.show();
//        stage.setResizable(false);
        Stage stage1 = (Stage) btnProduct.getScene().getWindow();
        stage1.close();
    }


    public void openPOS() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("pos-view.fxml"));
        Stage stage = new Stage();
        stage.setTitle("PDV)");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
        stage.setScene(new Scene(root));
        stage.show();
//        stage.setResizable(false);
        Stage stage1 = (Stage) btnPOS.getScene().getWindow();
        stage1.close();
    }

    public void loadIcons() {
        btnProduct.setGraphic(new FontIcon(BootstrapIcons.CART3));
        btnSale.setGraphic(new FontIcon(BootstrapIcons.CART_CHECK));
        btnClient.setGraphic(new FontIcon(BootstrapIcons.PEOPLE));
        btnPOS.setGraphic(new FontIcon(BootstrapIcons.CASH_STACK));
        btnStock.setGraphic(new FontIcon(BootstrapIcons.ARROW_LEFT_RIGHT));
        btnFinance.setGraphic(new FontIcon(BootstrapIcons.WALLET2));
        btnRepport.setGraphic(new FontIcon(BootstrapIcons.BAR_CHART_LINE));
        btnCategory.setGraphic(new FontIcon(BootstrapIcons.COLLECTION));
        btnNotification.setGraphic(new FontIcon(BootstrapIcons.BELL));
        btnWorker.setGraphic(new FontIcon(BootstrapIcons.PERSON_BADGE));
        btnReceipt.setGraphic(new FontIcon(BootstrapIcons.RECEIPT));
        btnSetting.setGraphic(new FontIcon(BootstrapIcons.GEAR));
        btnPrescription.setGraphic(new FontIcon(BootstrapIcons.FILE_EARMARK_MEDICAL));
    }
}
