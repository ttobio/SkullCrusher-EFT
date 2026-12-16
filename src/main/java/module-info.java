module com.example.skullcrusher {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.sql;

    opens com.example.skullcrusher to javafx.fxml;
    opens com.example.skullcrusher.controller to javafx.fxml;
    opens com.example.skullcrusher.model to javafx.base;

    exports com.example.skullcrusher;
    exports com.example.skullcrusher.controller;
    exports com.example.skullcrusher.model;
}