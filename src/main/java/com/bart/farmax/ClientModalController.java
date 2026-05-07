package com.bart.farmax;

import backend.Client;
import com.google.gson.Gson;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


public class ClientModalController {

    private static final String API_URL = "http://localhost/farmax-backend/tb_client.php";

    private Client currentClient;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtPhone;

    @FXML
    private TextField txtDoc;

    @FXML
    private TextField txtAdress;

    @FXML
    private TextArea txtNote;


    public void cleanClientField() {
        txtAdress.setText("");
        txtDoc.setText("");
        txtNote.setText("");
        txtName.setText("");
        txtPhone.setText("");
    }

    @FXML
    public void insertClient() throws Exception {
        if (txtName.getText().isEmpty() || txtName.getText().equals("") || txtName.getText().equals(" ")) {
            showMessage("Campos vazios", "Precisa informar pelomenos o nome.");
        }

        String adress = txtAdress.getText();
        String doc = txtDoc.getText();
        String note = txtNote.getText();
        String name = txtName.getText();
        String phone = txtPhone.getText();

//        Criando o objecto
        Client myClient = new Client();
        myClient.setAdress(adress);
        myClient.setDocument_number(doc);
        myClient.setNotes(note);
        myClient.setCustomer_name(name);
        myClient.setPhone(phone);

//        Covertendo o meu objecto para json
        Gson gson = new Gson();
        String json = gson.toJson(myClient);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Status: " + response.statusCode());
            if (response.statusCode() == 200){
                showMessage("Sucesso","Cliente cadastrado com sucesso. ");
            }
            System.out.println("Resposta: " + response.body());
        } catch (Exception e) {
            showMessage("Erro", "Erro na requisição!");
        }

    }

    // alerta
    public void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
