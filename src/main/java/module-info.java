module cl.duoc.cumbrerent {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.cumbrerent to javafx.fxml;
    opens cl.duoc.cumbrerent.controller to javafx.fxml;
    exports cl.duoc.cumbrerent;
}