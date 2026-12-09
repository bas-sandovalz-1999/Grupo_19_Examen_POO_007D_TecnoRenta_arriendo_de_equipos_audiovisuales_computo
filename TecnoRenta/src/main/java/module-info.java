module cl.duoc {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;


    opens cl.duoc to javafx.fxml;
    opens cl.duoc.controller to javafx.fxml;
    opens cl.duoc.model to javafx.base;
    exports cl.duoc;
}