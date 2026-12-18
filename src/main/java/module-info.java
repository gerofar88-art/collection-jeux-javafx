module com.exemple.collection {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens com.exemple.collection to javafx.fxml, com.google.gson;
    exports com.exemple.collection;
}
