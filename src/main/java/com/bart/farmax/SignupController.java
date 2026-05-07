package com.bart.farmax;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static javafx.stage.Modality.APPLICATION_MODAL;

public class SignupController {

    @FXML
    private AnchorPane root1;

    @FXML
    private RadioButton rdAdministrator;

    public SignupController() {
    }

    @FXML
    private TextField txtFirstName;

    @FXML
    private TextField txtLastName;

    @FXML
    private TextField txtPassword;

    @FXML
    private TextField txtConfirmPassword;

    @FXML
    private TextField txtUserName;

    @FXML
    private TextField txtCompanyCode;

    private static final String BASE_URL = "http://localhost/farmax-backend/register.php/"; // altera conforme teu caso

    @FXML
    public void saveUser(){
        if (rdAdministrator.isSelected()){
            loadAdminCodeView();
        } else {

            if (txtFirstName.getText().isEmpty() || txtLastName.getText().isEmpty() || txtUserName.getText().isEmpty() || txtCompanyCode.getText().isEmpty() || txtPassword.getText().isEmpty() || txtConfirmPassword.getText().isEmpty()){
                showMessage("Campos em branco!","Preencha todos os campos e tente novamente.");
            } else if (!txtPassword.getText().equals(txtConfirmPassword.getText())){
                showMessage("Incompatibilidade!","As palvaras passes não são iguais.");
            } else {
                String fullName = txtFirstName.getText()+" "+ txtLastName.getText();
//                showMessage("Sucesso!","Bom trabalho.");
                registerUser(fullName, txtUserName.getText(), txtPassword.getText());
                cancel();
            }
//            cancel();
        }
    }

    public void showMessage(String title, String msg){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // // Método para registrar um novo usuário
    public static void registerUser(String fullName, String userName, String password) {
        try {
            String json = String.format( "{\"full_name\":\"%s\", \"user_name\":\"%s\", \"user_password\":\"%s\"}", fullName, userName, password );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "register.php"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Resposta do servidor (Register): " + response.body());

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("AVISO!");
                alert.setHeaderText(null);
                alert.setContentText("Resposta do servidor (Register): " + response.body());
                alert.showAndWait();

        } catch (IOException | InterruptedException e) {
            System.out.println("Erro ao registrar: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("AVISO!");
            alert.setHeaderText(null);
            alert.setContentText("Erro ao registrar: " + e.getMessage());
            alert.showAndWait();
        }
    }


    @FXML
    public void cancel() {

        try {

            Stage stage = new Stage();
            Stage stage1 = (Stage) root1.getScene().getWindow();
            stage1.close();
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Farmax - Login");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            scene.setFill(Color.TRANSPARENT);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (Exception e){}

    }

    public void loadAdminCodeView(){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("admin-code-view.fxml"));
            Parent modalRoot = fxmlLoader.load();
            Stage modalStage = new Stage();
            modalRoot.requestFocus();
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("É um admin?");
            Scene modalScene = new Scene(modalRoot);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (Exception e){}
    }
}
