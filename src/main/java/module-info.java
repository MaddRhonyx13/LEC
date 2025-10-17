module com.example.tumisanglecapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.tumisanglecapp to javafx.fxml;
    exports com.example.tumisanglecapp;
}