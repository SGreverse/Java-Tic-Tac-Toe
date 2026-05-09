module com.serverxo {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.sql;
    opens com.serverxo.ServerSideNetwork to javafx.fxml,com.google.gson;
    opens com.serverxo.BusinessLogic to com.google.gson;
    opens com.serverxo.DataBase.Model to com.google.gson,javafx.base;
    opens com.serverxo to javafx.fxml;
    exports com.serverxo;
}
