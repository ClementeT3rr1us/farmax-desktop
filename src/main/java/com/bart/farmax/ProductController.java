package com.bart.farmax;

import backend.Product;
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
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import static javafx.stage.Modality.*;

public class ProductController implements Initializable {

    @FXML
    private Button btnGoBack;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtBarCode;
    @FXML
    private TextField txtSupplier;
    @FXML
    private TextField txtCategory;
    @FXML
    private DatePicker txtDate1;
    @FXML
    private DatePicker txtDate2;
    @FXML
    private Button btnPrevious;
    @FXML
    private Button btnNext;
    @FXML
    private Label lblPageNumber;
    @FXML
    private TableView<Product> productTable;

    private final String API_URL = "http://localhost/farmax-backend/tb_stock.php"; // mantém seu endpoint
    private int currentPage = 1;
    private final int limit = 12; // ajuste para 10 se preferir

    private void setupColumns() {
        TableColumn<Product, String> nameCol = new TableColumn<>("Nome Comerical");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("commercial_name"));

        TableColumn<Product, String> genericCol = new TableColumn<>("Nome Genérico");
        genericCol.setCellValueFactory(new PropertyValueFactory<>("generic_name"));

        TableColumn<Product, Integer> barCol = new TableColumn<>("Código de barras");
        barCol.setCellValueFactory(new PropertyValueFactory<>("barcode_number"));

        TableColumn<Product, String> categoryCol = new TableColumn<>("Categoria");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Product, String> farmFormCol = new TableColumn<>("Forma farmaceutica");
        farmFormCol.setCellValueFactory(new PropertyValueFactory<>("pharmaceutical_form"));

        TableColumn<Product, String> dosageCol = new TableColumn<>("Dosagem");
        dosageCol.setCellValueFactory(new PropertyValueFactory<>("dosage"));

        TableColumn<Product, String> presentationCol = new TableColumn<>("Apresentação");
        presentationCol.setCellValueFactory(new PropertyValueFactory<>("presentation"));

        TableColumn<Product, Integer> current_quantityCol = new TableColumn<>("Quantidade actual");
        current_quantityCol.setCellValueFactory(new PropertyValueFactory<>("current_quantity"));

        TableColumn<Product, Integer> minimum_quantityCol = new TableColumn<>("Quantidade mínima");
        minimum_quantityCol.setCellValueFactory(new PropertyValueFactory<>("minimum_quantity"));

        TableColumn<Product, String> purchase_priceCol = new TableColumn<>("Preço de compra");
        purchase_priceCol.setCellValueFactory(new PropertyValueFactory<>("purchase_price"));

        TableColumn<Product, Double> salePriceCol = new TableColumn<>("Preço de Venda");
        salePriceCol.setCellValueFactory(new PropertyValueFactory<>("sale_price"));

        TableColumn<Product, String> batch_numberCol = new TableColumn<>("Número de lote");
        batch_numberCol.setCellValueFactory(new PropertyValueFactory<>("batch_number"));

        TableColumn<Product, String> expiration_dateCol = new TableColumn<>("Data de expiração");
        expiration_dateCol.setCellValueFactory(new PropertyValueFactory<>("expiration_date"));

        TableColumn<Product, String> supplierCol = new TableColumn<>("Fornecedor");
        supplierCol.setCellValueFactory(new PropertyValueFactory<>("supplier"));

        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("stock_id"));

        TableColumn<Product, String> photoCol = new TableColumn<>("Foto");
        photoCol.setCellValueFactory(new PropertyValueFactory<>("photo"));
        photoCol.setCellFactory(col -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            private final StackPane container = new StackPane(imageView);

            {
                imageView.setFitWidth(30);
                imageView.setFitHeight(30);
                imageView.setPreserveRatio(true);
                container.setPrefSize(35, 35);
                container.setStyle("-fx-alignment: center;");
            }

            @Override
            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);
                if (empty || imagePath == null || imagePath.isEmpty()) {
                    setGraphic(null);
                    return;
                }

                try {
                    String fullUrl = "http://localhost/farmax-backend/" + imagePath;

                    Image image = new Image(fullUrl, false);
                    if (image.isError()) {
                        setGraphic(new Label("X"));
                    } else {
                        imageView.setImage(image);
                        setGraphic(container);
                    }
                } catch (Exception e) {
                    setGraphic(new Label("X"));
                }
            }
        });

        TableColumn<Product, String> created_atCol = new TableColumn<>("Criação");
        created_atCol.setCellValueFactory(new PropertyValueFactory<>("created_at"));

        TableColumn<Product, String> updated_atCol = new TableColumn<>("Atualização");
        updated_atCol.setCellValueFactory(new PropertyValueFactory<>("updated_at"));

        productTable.getColumns().addAll(
                nameCol, genericCol, barCol, categoryCol, farmFormCol, dosageCol, presentationCol,
                current_quantityCol, minimum_quantityCol, purchase_priceCol, salePriceCol,
                batch_numberCol, expiration_dateCol, supplierCol, photoCol, idCol, created_atCol, updated_atCol
        );
    }

    private void loadProducts() {
        StringBuilder urlBuilder = new StringBuilder(API_URL);
        urlBuilder.append("?page=").append(currentPage).append("&limit=").append(limit);

        if (!txtName.getText().isEmpty()) {
            urlBuilder.append("&name=").append(encode(txtName.getText()));
        }
        if (!txtBarCode.getText().isEmpty()) {
            urlBuilder.append("&barcode=").append(encode(txtBarCode.getText()));
        }
        if (!txtSupplier.getText().isEmpty()) {
            urlBuilder.append("&supplier=").append(encode(txtSupplier.getText()));
        }
        if (!txtCategory.getText().isEmpty()) {
            urlBuilder.append("&category=").append(encode(txtCategory.getText()));
        }
        if (txtDate1.getValue() != null && txtDate2.getValue() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            urlBuilder.append("&from_date=").append(encode(txtDate1.getValue().format(formatter)));
            urlBuilder.append("&to_date=").append(encode(txtDate2.getValue().format(formatter)));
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
                Type listType = new TypeToken<List<Product>>() {
                }.getType();
                List<Product> productList = gson.fromJson(parsed.getAsJsonArray(), listType);
                ObservableList<Product> data = FXCollections.observableArrayList(
                        productList != null ? productList : List.of()
                );
                Platform.runLater(() -> {
                    productTable.setItems(data);
                    productTable.refresh();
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
            Type listType = new TypeToken<List<Product>>() {
            }.getType();
            List<Product> productList = gson.fromJson(results, listType);
            ObservableList<Product> data = FXCollections.observableArrayList(
                    productList != null ? productList : List.of()
            );

            Platform.runLater(() -> {
                productTable.setItems(data);
                productTable.refresh();
                lblPageNumber.setText("Página: " + (obj.has("page") ? obj.get("page").getAsInt() : currentPage));
            });
        } catch (Exception ex) {
            Platform.runLater(() -> showMessage("Erro ao processar dados", ex.getMessage()));
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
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
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("product-modal.fxml"));
            Parent modalRoot = fxmlLoader.load();
            Stage modalStage = new Stage();
            modalRoot.requestFocus();
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("Adicinar Produto");
            Scene modalScene = new Scene(modalRoot);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalStage.setResizable(false);
            modalStage.showAndWait();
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

    // Funções para paginação
    public void previousPage() {
        if (currentPage > 1) {
            currentPage--;
            loadProducts();
        }
    }

    public void nextPage() {
        // sem total de páginas da API, avançamos; se vier vazio, você pode desabilitar botão depois
        currentPage++;
        loadProducts();
    }

    // Disparo de pesquisa ao pressionar Enter/Action
    public void applyFilters() {
        currentPage = 1; // sempre reinicia na página 1 ao aplicar filtros
        loadProducts();
    }

    //    Metodo para abrir o modal com dados para editar ou apagar
    public void openEditDeleteModal() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Aviso", "Selecione um produto na tabela primeiro.");
            return;
        }
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("product-modal.fxml"));
            Parent modalRoot = fxmlLoader.load();

//            Pega o controller do modal
            ProductModalController modalController = fxmlLoader.getController();
//            Passa o produto selecionado para o modal
            modalController.setProduct(selected);

            Stage modalStage = new Stage();
            modalStage.initModality(APPLICATION_MODAL);
            modalStage.setTitle("Editar/Excluir Produto");
            Scene modalScene = new Scene(modalRoot);
            modalStage.setScene(modalScene);
            modalStage.getIcons().add(new Image(getClass().getResourceAsStream("/imgs/app_icon.png")));
            modalStage.setResizable(false);
            modalStage.showAndWait();
//            Recarrega a tabela quando fechar o modal
            loadProducts();
        } catch (Exception e) {
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupColumns();
        // Ações de Enter (Action) para leitores de código de barras e campos de texto
        txtName.setOnKeyReleased(e -> applyFilters());
        txtBarCode.setOnAction(e -> applyFilters());
        txtSupplier.setOnKeyReleased(e -> applyFilters());
        txtCategory.setOnKeyReleased(e -> applyFilters());
        // Ações para DatePicker (quando confirmar seleção)
        txtDate1.setOnAction(e -> applyFilters());
        txtDate2.setOnAction(e -> applyFilters());
        // Botões de paginação
        btnPrevious.setOnAction(e -> previousPage());
        btnNext.setOnAction(e -> nextPage());

        productTable.setRowFactory(tv -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    openEditDeleteModal();
                }
            });
            return row;
        });

        loadProducts();
    }
}