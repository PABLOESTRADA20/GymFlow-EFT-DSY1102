module cl.duoc.gimnasio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.logging;
    requires org.mariadb.jdbc;

    exports cl.duoc.gimnasio;

    opens cl.duoc.gimnasio to javafx.graphics, javafx.fxml;
    opens cl.duoc.gimnasio.controller to javafx.fxml;
    opens cl.duoc.gimnasio.model to javafx.base;
    opens cl.duoc.gimnasio.dto to javafx.base;
}
