module com.xo {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    opens com.xo.ClientSideNetwork to com.google.gson;
    opens com.xo.Model to com.google.gson;
    opens com.xo to javafx.fxml;
    exports com.xo;
}
