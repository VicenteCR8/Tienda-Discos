module cl.duoc.tiendadiscos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens cl.duoc.tiendadiscos to javafx.fxml;
    opens cl.duoc.tiendadiscos.controller to javafx.fxml;

    exports cl.duoc.tiendadiscos;
    exports cl.duoc.tiendadiscos.controller;

}
