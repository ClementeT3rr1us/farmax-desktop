package backend;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Product {

    // 🔹 Campos privados (não públicos)
    @Expose
    @SerializedName("stock_id")
    private int stock_id;

    @Expose
    @SerializedName("commercial_name")
    private String commercial_name;

    @Expose
    @SerializedName("generic_name")
    private String generic_name;

    @Expose
    @SerializedName("barcode_number")
    private String barcode_number;

    @Expose
    @SerializedName("category")
    private String category;

    @Expose
    @SerializedName("pharmaceutical_form")
    private String pharmaceutical_form;

    @Expose
    @SerializedName("dosage")
    private String dosage;

    @Expose
    @SerializedName("presentation")
    private String presentation;

    @Expose
    @SerializedName("current_quantity")
    private int current_quantity;

    @Expose
    @SerializedName("minimum_quantity")
    private int minimum_quantity;

    @Expose
    @SerializedName("purchase_price")
    private double purchase_price;

    @Expose
    @SerializedName("sale_price")
    private double sale_price;

    @Expose
    @SerializedName("batch_number")
    private String batch_number;

    @Expose
    @SerializedName("expiration_date")
    private String expiration_date;

    @Expose
    @SerializedName("supplier")
    private String supplier;

    @Expose
    @SerializedName("photo")
    private String photo;

    @Expose
    @SerializedName("created_at")
    private String created_at;

    @Expose
    @SerializedName("updated_at")
    private String updated_at;


    // 🔹 Construtor vazio (Gson precisa)
    public Product() {
    }

    // 🔹 Getters e Setters
    public int getStock_id() {
        return stock_id;
    }

    public void setStock_id(int stock_id) {
        this.stock_id = stock_id;
    }

    public String getCommercial_name() {
        return commercial_name;
    }

    public void setCommercial_name(String commercial_name) {
        this.commercial_name = commercial_name;
    }

    public String getGeneric_name() {
        return generic_name;
    }

    public void setGeneric_name(String generic_name) {
        this.generic_name = generic_name;
    }

    public String getBarcode_number() {
        return barcode_number;
    }

    public void setBarcode_number(String barcode_number) {
        this.barcode_number = barcode_number;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPharmaceutical_form() {
        return pharmaceutical_form;
    }

    public void setPharmaceutical_form(String pharmaceutical_form) {
        this.pharmaceutical_form = pharmaceutical_form;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getPresentation() {
        return presentation;
    }

    public void setPresentation(String presentation) {
        this.presentation = presentation;
    }

    public int getCurrent_quantity() {
        return current_quantity;
    }

    public void setCurrent_quantity(int current_quantity) {
        this.current_quantity = current_quantity;
    }

    public int getMinimum_quantity() {
        return minimum_quantity;
    }

    public void setMinimum_quantity(int minimum_quantity) {
        this.minimum_quantity = minimum_quantity;
    }

    public double getPurchase_price() {
        return purchase_price;
    }

    public void setPurchase_price(double purchase_price) {
        this.purchase_price = purchase_price;
    }

    public double getSale_price() {
        return sale_price;
    }

    public void setSale_price(double sale_price) {
        this.sale_price = sale_price;
    }

    public String getBatch_number() {
        return batch_number;
    }

    public void setBatch_number(String batch_number) {
        this.batch_number = batch_number;
    }

    public String getExpiration_date() {
        return expiration_date;
    }

    public void setExpiration_date(String expiration_date) {
        this.expiration_date = expiration_date;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }
}