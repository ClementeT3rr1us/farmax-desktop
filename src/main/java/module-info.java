module com.bart.farmax {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.bootstrapicons;
    requires java.desktop;
    requires java.sql;
    requires java.net.http;
    requires com.google.gson;

//    abrir o pacote backend para o gson
    opens backend to javafx.base, com.google.gson;

    opens com.bart.farmax to javafx.fxml;
    exports com.bart.farmax;
}