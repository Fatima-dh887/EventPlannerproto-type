package client.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GuiMain extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(GuiMain.class.getResource("/client/gui/SupplierView.fxml"));
        Parent root = loader.load();
        SupplierController controller = loader.getController();
        Scene scene = new Scene(root, 1020, 650);
        scene.getStylesheets().add(GuiMain.class.getResource("/client/gui/supplier.css").toExternalForm());
        stage.setTitle("EventPlanner | Supplier Management");
        stage.setScene(scene);
        stage.setMinWidth(820);
        stage.setMinHeight(520);
        stage.setOnCloseRequest(event -> controller.disconnect());
        stage.show();
        controller.connect("localhost", 5555);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
