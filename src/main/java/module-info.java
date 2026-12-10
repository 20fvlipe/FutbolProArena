module cl.duoc.futbolproarena {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.futbolproarena to javafx.fxml;
    opens cl.duoc.futbolproarena.controller to javafx.fxml;
    opens cl.duoc.futbolproarena.model to javafx.base;

    exports cl.duoc.futbolproarena;
}