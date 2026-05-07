package com.bart.farmax;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static javafx.stage.Modality.APPLICATION_MODAL;

public class HelloController {
    @FXML
    private Button btnLogin;

    @FXML
    private TextField txtUser;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label txtSignup;

    private static final String BASE_URL = "http://localhost/farmax-backend";


    public HelloController() {

    }

    @FXML
    protected void signIn() {

        System.out.println("\n=== Fazer login ===");
        String username = txtUser.getText();
        String password = txtPassword.getText();
        if (txtPassword.getText().isEmpty() || txtUser.getText().isEmpty()) {
            showMessage("Dados em falta!", "Preencha todos os campos e ttente novamente.");
        } else {
            login(username, password);
        }


    }

    @FXML
    public void signUp() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("signup-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(new Scene(root));
            stage.show();
            Stage stage1 = (Stage) txtSignup.getScene().getWindow();
            stage1.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(e);
        }
    }

    public void networkCheching() {

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("no-internet-modal.fxml"));
            Parent modalRoot = fxmlLoader.load();
            Stage modalStage = new Stage();
            modalRoot.requestFocus();
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("");
            Scene modalScene = new Scene(modalRoot);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalScene.setFill(Color.TRANSPARENT);
            modalStage.initStyle(StageStyle.TRANSPARENT);
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (Exception e) {
        }
        showMessage("Sem Conexão!", "Verfique sua conexão ");

    }

    public void login(String userName, String password) {

        try {
            String json = String.format("{\"user_name\":\"%s\", \"user_password\":\"%s\"}", userName, password);


            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/login.php"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Resposta do servidor (Login): " + response.body());
            if (response.body().contains("success")) {
                goToHome();
            } else {
                showMessage("Erro de autenticaçao!", "Verfique seus dados e tente novamente.");
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Erro ao fazer login: " + e.getMessage());
        }

    }


    private void goToHome() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("home-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Tela Home");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            stage.setScene(new Scene(root));
            stage.show();
            stage.setResizable(false);
            Stage stage1 = (Stage) btnLogin.getScene().getWindow();
            stage1.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showAlertModal() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("result-modal.fxml"));
            Parent modalRoot = fxmlLoader.load();
            Stage modalStage = new Stage();
            modalRoot.requestFocus();
            modalStage.initStyle(StageStyle.TRANSPARENT);
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("Finalizar Venda");
            Scene modalScene = new Scene(modalRoot);
            modalScene.setFill(Color.TRANSPARENT);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}