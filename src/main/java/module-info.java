module com.mycompany.lab10 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql;

    opens com.mycompany.lab10 to javafx.fxml;
    opens model to javafx.base;
    exports com.mycompany.lab10;
}
