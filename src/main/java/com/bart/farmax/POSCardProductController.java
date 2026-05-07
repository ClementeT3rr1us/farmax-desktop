package com.bart.farmax;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;


public class POSCardProductController {
    @FXML
    private Pane card;
    @FXML
    private Label name;
    @FXML
    private Label price;
    @FXML
    private ImageView imagem;

    private String nome;
    private String preco;
    private String caminhoImagem;


    public void setData(String nome, String preco, String caminhoImagem){

        this.nome = nome;
        this.preco = preco;
        this.caminhoImagem = caminhoImagem;

        name.setText(nome);
        price.setText(preco +" kzs");

        try {
            Image img = new Image(getClass().getResourceAsStream(caminhoImagem));
            imagem.setImage(img);
        } catch (Exception e){
            e.printStackTrace();
            System.out.println("Erro ao carregar imagens: "+e.getMessage());
        }

        card.setOnMouseClicked(mouseEvent -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Inforção");
            alert.setHeaderText(null);
            alert.setContentText("Você escolheu: " + nome +" que custa: "+preco+" kzs");
            alert.showAndWait();
        });
    }


}
