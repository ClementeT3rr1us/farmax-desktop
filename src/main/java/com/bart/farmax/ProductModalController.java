package com.bart.farmax;

import backend.Product;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;

public class ProductModalController {

    private static final String API_URL = "http://localhost/farmax-backend/tb_stock.php";

    @FXML
    private ImageView imgToUpdate;
    private File selectedImage;
    private Product currentProduct;

    // Campos
    @FXML
    private TextField txtComercialName;
    @FXML
    private TextField txtGenericName;
    @FXML
    private TextField txtBarCode;
    @FXML
    private TextField txtPuchasePrice;
    @FXML
    private TextField txtSalePrice;
    @FXML
    private TextField txtSupplier;
    @FXML
    private TextField txtCategory;
    @FXML
    private TextField txtPharmForm;
    @FXML
    private TextField txtPresentation;
    @FXML
    private TextField txtBatchNumer;
    @FXML
    private TextField txtCurrentQuantity;
    @FXML
    private TextField txtDosage;
    @FXML
    private DatePicker txtExpirationDate;
    @FXML
    private TextField txtMinimumQuantity;

    @FXML
    public void chooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Escolher uma imagem");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg")
        );
        selectedImage = fileChooser.showOpenDialog(null);
        if (selectedImage != null) {
            Image img = new Image(selectedImage.toURI().toString());
            imgToUpdate.setImage(img);
        }
    }


    //   INSERT (POST MULTIPART)

    @FXML
    public void insertProduct() {
        try {
            sendMultipart(null); // null -> insert
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erro", "Falha ao adicionar produto: " + e.getMessage());
        }
    }


    //   UPDATE — com smart logic (com ou sem foto)

    @FXML
    public void updateProduct() {
        if (currentProduct == null) {
            showAlert("Erro", "Nenhum produto selecionado para editar.");
            return;
        }

        try {
            if (selectedImage != null) {
                // UPDATE com foto -> enviamos multipart POST com _method=PUT
                sendMultipart(currentProduct.getStock_id());
            } else {
                // UPDATE sem foto -> PUT urlencoded
                sendPutUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erro", "Falha ao atualizar produto: " + e.getMessage());
        }
    }


    //  DELETE

    @FXML
    public void deleteProduct() {
        if (currentProduct == null) {
            showAlert("Erro", "Nenhum produto selecionado para excluir.");
            return;
        }
        try {
            String body = "stock_id=" + enc(String.valueOf(currentProduct.getStock_id()));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .method("DELETE", HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                try {
                    JsonObject obj = JsonParser.parseString(response.body()).getAsJsonObject();
                    if (obj.has("error")) {
                        showAlert("Erro", obj.get("error").getAsString());
                    } else {
                        showAlert("Sucesso", obj.get("success").getAsString());
                        cleanField();
                    }
                } catch (Exception ex) {
                    showAlert("Sucesso", "Produto excluído com sucesso!");
                    cleanField();
                }
            } else {
                showAlert("Erro", "Falha ao excluir produto. Código: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erro", "Erro ao excluir produto: " + e.getMessage());
        }
    }


    //    MULTIPART (INSERT E UPDATE COM FOTO)

    private void sendMultipart(Integer idForUpdate) throws Exception {
        String boundary = "----Boundary" + System.currentTimeMillis();
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        // campos - utiliza addField helper
        addField(output, boundary, "commercial_name", txtComercialName.getText(), true);
        addField(output, boundary, "generic_name", txtGenericName.getText(), false);
        addField(output, boundary, "barcode_number", txtBarCode.getText(), false);
        addField(output, boundary, "purchase_price", safeDecimal(txtPuchasePrice.getText()), true);
        addField(output, boundary, "sale_price", safeDecimal(txtSalePrice.getText()), true);
        addField(output, boundary, "supplier", txtSupplier.getText(), false);
        addField(output, boundary, "category", txtCategory.getText(), false);
        addField(output, boundary, "pharmaceutical_form", txtPharmForm.getText(), false);
        addField(output, boundary, "presentation", txtPresentation.getText(), false);
        addField(output, boundary, "batch_number", txtBatchNumer.getText(), false);
        addField(output, boundary, "current_quantity", safeNumber(txtCurrentQuantity.getText()), true);
        addField(output, boundary, "dosage", txtDosage.getText(), false);
        addField(output, boundary, "minimum_quantity", safeNumber(txtMinimumQuantity.getText()), true);

        String expiration = txtExpirationDate.getValue() != null
                ? txtExpirationDate.getValue().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                : "";
        addField(output, boundary, "expiration_date", expiration, true);

        if (idForUpdate != null) {
            addField(output, boundary, "stock_id", String.valueOf(idForUpdate), true);
            // enviar _method=PUT para o PHP tratar como update via multipart
            addField(output, boundary, "_method", "PUT", true);
        }

        // arquivo
        if (selectedImage != null) {
            output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            String filename = selectedImage.getName();
            output.write(("Content-Disposition: form-data; name=\"photo\"; filename=\"" + filename + "\"\r\n").getBytes(StandardCharsets.UTF_8));
            String mime = Files.probeContentType(selectedImage.toPath());
            if (mime == null) mime = "application/octet-stream";
            output.write(("Content-Type: " + mime + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            output.write(Files.readAllBytes(selectedImage.toPath()));
            output.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }

        // final boundary
        output.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        byte[] body = output.toByteArray();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            // tenta ler JSON
            try {
                JsonObject obj = JsonParser.parseString(response.body()).getAsJsonObject();
                if (obj.has("error")) {
                    showAlert("Erro", obj.get("error").getAsString());
                    return;
                } else if (obj.has("success")) {
                    showAlert("Sucesso", obj.get("success").getAsString());
                    cleanField();
                    return;
                }
            } catch (Exception ignored) {
            }
            // fallback
            showAlert("Sucesso", idForUpdate == null ? "Produto inserido!" : "Produto atualizado!");
            cleanField();
        } else {
            showAlert("Erro", "Falha: " + response.statusCode() + " - " + response.body());
        }
    }

    // helper para adicionar campo multipart
    private void addField(ByteArrayOutputStream output, String boundary, String name, String value, boolean sendIfEmpty) throws Exception {
        if (!sendIfEmpty) {
            if (value == null) return;
            if (value.trim().isEmpty()) return;
        }
        if (value == null) value = "";
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(value.getBytes(StandardCharsets.UTF_8));
        output.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }


    //  UPDATE NORMAL (SEM FOTO) via PUT x-www-form-urlencoded

    private void sendPutUpdate() throws Exception {
        String expiration = txtExpirationDate.getValue() != null
                ? txtExpirationDate.getValue().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                : "";

        StringBuilder sb = new StringBuilder();
        sb.append("stock_id=").append(enc(String.valueOf(currentProduct.getStock_id())));
        sb.append("&commercial_name=").append(enc(txtComercialName.getText()));
        sb.append("&generic_name=").append(enc(txtGenericName.getText()));
        sb.append("&barcode_number=").append(enc(txtBarCode.getText()));
        sb.append("&purchase_price=").append(enc(safeDecimal(txtPuchasePrice.getText())));
        sb.append("&sale_price=").append(enc(safeDecimal(txtSalePrice.getText())));
        sb.append("&supplier=").append(enc(txtSupplier.getText()));
        sb.append("&category=").append(enc(txtCategory.getText()));
        sb.append("&pharmaceutical_form=").append(enc(txtPharmForm.getText()));
        sb.append("&presentation=").append(enc(txtPresentation.getText()));
        sb.append("&batch_number=").append(enc(txtBatchNumer.getText()));
        sb.append("&current_quantity=").append(enc(safeNumber(txtCurrentQuantity.getText())));
        sb.append("&dosage=").append(enc(txtDosage.getText()));
        sb.append("&expiration_date=").append(enc(expiration));
        sb.append("&minimum_quantity=").append(enc(safeNumber(txtMinimumQuantity.getText())));

        String body = sb.toString();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method("PUT", HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            try {
                JsonObject obj = JsonParser.parseString(response.body()).getAsJsonObject();
                if (obj.has("error")) {
                    showAlert("Erro", obj.get("error").getAsString());
                    return;
                } else if (obj.has("success")) {
                    showAlert("Sucesso", obj.get("success").getAsString());
                    return;
                }
            } catch (Exception ignored) {
            }
            showAlert("Sucesso", "Produto atualizado!");
        } else {
            showAlert("Erro", "Falha ao atualizar produto. Código: " + response.statusCode() + " - " + response.body());
        }
    }


    //  UTILITÁRIOS

    private String enc(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            return "";
        }
    }

    private String safeNumber(String v) {
        if (v == null) return "0";
        v = v.trim().replace(",", ".");
        if (v.isEmpty()) return "0";
        try {
            double d = Double.parseDouble(v);
            return String.valueOf((int) Math.round(d));
        } catch (Exception e) {
            return "0";
        }
    }

    private String safeDecimal(String v) {
        if (v == null) return "0.00";
        v = v.trim().replace(",", ".");
        if (v.isEmpty()) return "0.00";
        try {
            double d = Double.parseDouble(v);
            return String.format(java.util.Locale.US, "%.2f", d);
        } catch (Exception e) {
            return "0.00";
        }
    }

    // limpa campos
    public void cleanField() {
        txtBarCode.setText("");
        txtBatchNumer.setText("");
        txtCategory.setText("");
        txtDosage.setText("");
        txtComercialName.setText("");
        txtCurrentQuantity.setText("");
        txtGenericName.setText("");
        txtMinimumQuantity.setText("");
        txtPharmForm.setText("");
        txtPresentation.setText("");
        txtPuchasePrice.setText("");
        txtSalePrice.setText("");
        txtSupplier.setText("");
        txtExpirationDate.setValue(null);

        try {
            imgToUpdate.setImage(new Image(getClass().getResourceAsStream("/imgs/20250906_024804.png")));
        } catch (Exception ignored) {
        }

        selectedImage = null;
        currentProduct = null;
    }

    // popula modal com dados do produto
    public void setProduct(Product product) {
        this.currentProduct = product;

        txtComercialName.setText(product.getCommercial_name());
        txtGenericName.setText(product.getGeneric_name());
        txtBarCode.setText(product.getBarcode_number());
        txtPuchasePrice.setText(String.valueOf(product.getPurchase_price()));
        txtSalePrice.setText(String.valueOf(product.getSale_price()));
        txtSupplier.setText(product.getSupplier());
        txtCategory.setText(product.getCategory());
        txtPharmForm.setText(product.getPharmaceutical_form());
        txtPresentation.setText(product.getPresentation());
        txtBatchNumer.setText(product.getBatch_number());
        txtCurrentQuantity.setText(String.valueOf(product.getCurrent_quantity()));
        txtDosage.setText(product.getDosage());
        txtMinimumQuantity.setText(String.valueOf(product.getMinimum_quantity()));

        if (product.getExpiration_date() != null && !product.getExpiration_date().isEmpty()) {
            txtExpirationDate.setValue(java.time.LocalDate.parse(product.getExpiration_date()));
        } else {
            txtExpirationDate.setValue(null);
        }

        if (product.getPhoto() != null && !product.getPhoto().isEmpty()) {
            try {
                Image img = new Image("http://localhost/farmax-backend/" + product.getPhoto(), false);
                imgToUpdate.setImage(img);
            } catch (Exception ignored) {
            }
        } else {
            imgToUpdate.setImage(null);
        }
    }

    // alerta
    public void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}