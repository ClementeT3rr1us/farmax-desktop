package com.bart.farmax;

import backend.Client;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ResourceBundle;

import static javafx.stage.Modality.APPLICATION_MODAL;

public class ClientController implements Initializable {

    @FXML
    private Button btnGoBack;

    @FXML
    private Button btnPrevious;

    @FXML
    private Button btnNext;

    @FXML
    private Label lblPageNumber;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtPhoneNumber;

    @FXML
    private TextField txtDocumentNumber;

    @FXML
    private TableView<Client> clientTable;

    private final String API_URL = "http://localhost/farmax-backend/tb_client.php"; // mantém seu endpoint
    private int currentPage = 1;
    private final int limit = 12; // ajuste para 10 se preferir


    private void setupColumns() {
        TableColumn<Client, String> nameCol = new TableColumn<>("Nome");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("customer_name"));

        TableColumn<Client, String> phoneCol = new TableColumn<>("Telefone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Client, String> documentCol = new TableColumn<>("Document. Identificação");
        documentCol.setCellValueFactory(new PropertyValueFactory<>("document_number"));

        TableColumn<Client, String> adressCol = new TableColumn<>("Endereço");
        adressCol.setCellValueFactory(new PropertyValueFactory<>("adress"));

        TableColumn<Client, String> notesCol = new TableColumn<>("Nota");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));

        TableColumn<Client, Integer> customerCol = new TableColumn<>("ID");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customer_id"));

        TableColumn<Client, String> created_atCol = new TableColumn<>("Criação");
        created_atCol.setCellValueFactory(new PropertyValueFactory<>("created_at"));


        clientTable.getColumns().addAll(nameCol, phoneCol, documentCol, adressCol, notesCol, customerCol, created_atCol);
    }

    private void loadClients() {
        StringBuilder urlBuilder = new StringBuilder(API_URL);
        urlBuilder.append("?page=").append(currentPage).append("&limit=").append(limit);

        if (!txtName.getText().isEmpty()) {
            urlBuilder.append("&name=").append(encode(txtName.getText()));
        }
        if (!txtPhoneNumber.getText().isEmpty()) {
            urlBuilder.append("&phone=").append(encode(txtPhoneNumber.getText()));
        }
        if (!txtDocumentNumber.getText().isEmpty()) {
            urlBuilder.append("&doc=").append(encode(txtDocumentNumber.getText()));
        }



        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .GET()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenAccept(this::parseAndDisplay)
                .exceptionally(e -> {
                    showMessage("Erro na requisição", "Erro: " + e.getMessage());
                    return null;
                });
    }

    private void parseAndDisplay(String jsonResponse) {
        try {
            Gson gson = new GsonBuilder().serializeNulls().disableHtmlEscaping().create();
            JsonElement parsed = JsonParser.parseString(jsonResponse);

            // Caso venha um array puro
            if (parsed.isJsonArray()) {
                Type listType = new TypeToken<List<Client>>() {
                }.getType();
                List<Client> clientList = gson.fromJson(parsed.getAsJsonArray(), listType);
                ObservableList<Client> data = FXCollections.observableArrayList(
                        clientList != null ? clientList : List.of()
                );
                Platform.runLater(() -> {
                    clientTable.setItems(data);
                    clientTable.refresh();
                    lblPageNumber.setText("Página: " + currentPage);
                });
                return;
            }

            // Caso venha um objeto
            JsonObject obj = parsed.getAsJsonObject();

            // Se vier erro
            if (obj.has("error")) {
                String msg = obj.get("error").isJsonPrimitive() ? obj.get("error").getAsString() : "Erro do servidor";
                Platform.runLater(() -> showMessage("Erro do servidor", msg));
                return;
            }

            // Se não tiver "results"
            if (!obj.has("results") || !obj.get("results").isJsonArray()) {
                Platform.runLater(() -> showMessage("Erro", "Resposta inválida do servidor."));
                return;
            }

            JsonArray results = obj.getAsJsonArray("results");
            Type listType = new TypeToken<List<Client>>() {
            }.getType();
            List<Client> clientList = gson.fromJson(results, listType);
            ObservableList<Client> data = FXCollections.observableArrayList(
                    clientList != null ? clientList : List.of()
            );

            Platform.runLater(() -> {
                clientTable.setItems(data);
                clientTable.refresh();
                lblPageNumber.setText("Página: " + (obj.has("page") ? obj.get("page").getAsInt() : currentPage));
            });
        } catch (Exception ex) {
            Platform.runLater(() -> showMessage("Erro ao processar dados", ex.getMessage()));
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }


    private static void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void goBack() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("home-view.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Tela Home");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
        stage.setScene(new Scene(root));
        stage.show();
        stage.setResizable(false);
        Stage stage1 = (Stage) btnGoBack.getScene().getWindow();
        stage1.close();
    }

    public void openModal() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("client-modal.fxml"));
            Parent modalRoot = fxmlLoader.load();
            Stage modalStage = new Stage();
            modalRoot.requestFocus();
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("Dados do cliente");
            Scene modalScene = new Scene(modalRoot);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalStage.setResizable(false);
            modalStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Funções para paginação
    public void previousPage() {
        if (currentPage > 1) {
            currentPage--;
            loadClients();
        }
    }

    public void nextPage() {
        // sem total de páginas da API, avançamos; se vier vazio, você pode desabilitar botão depois
        currentPage++;
        loadClients();
    }

    // Disparo de pesquisa ao pressionar Enter/Action
    public void applyFilters() {
        currentPage = 1; // sempre reinicia na página 1 ao aplicar filtros
        loadClients();
    }


    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupColumns();
        txtName.setOnKeyReleased(e -> applyFilters());
        txtPhoneNumber.setOnKeyReleased(e -> applyFilters());
        txtDocumentNumber.setOnKeyReleased(e -> applyFilters());
        btnPrevious.setOnAction(e -> previousPage());
        btnNext.setOnAction(e -> nextPage());
//        Fazer colunas ocuparem toda a tabela
        clientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        loadClients();
    }


}
