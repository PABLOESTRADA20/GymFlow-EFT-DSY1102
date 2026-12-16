module cl.gymflow.gimnasio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.logging;
    requires org.mariadb.jdbc;

    exports cl.gymflow.gimnasio;

    opens cl.gymflow.gimnasio to javafx.graphics, javafx.fxml;
    opens cl.gymflow.gimnasio.controller to javafx.fxml;
    opens cl.gymflow.gimnasio.model to javafx.base;
    opens cl.gymflow.gimnasio.dto to javafx.base;
}
