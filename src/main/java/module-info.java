module com.duoc.veterinaria {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.sql;

    opens com.duoc.veterinaria to javafx.fxml;
    exports com.duoc.veterinaria;
    exports com.duoc.veterinaria.controller;
    opens com.duoc.veterinaria.controller to javafx.fxml;

    opens com.duoc.veterinaria.model to javafx.base;
}
