package Util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.util.Map;

public final class SceneManager {
    private static final Map<String, String> PAGES = Map.of(
        "Dashboard", "Dashboard", "Add Book", "AddBook", "Add Member", "AddMember",
        "Manage Members", "ManageMembers", "Issue Book", "IssueBook", "Return Book", "ReturnBook",
        "Borrowing History", "BorrowingHistory");

    private SceneManager() {}

    public static Parent load(String page) throws java.io.IOException {
        Parent root = FXMLLoader.load(SceneManager.class.getResource("/fxml/" + page + ".fxml"));
        if (root instanceof BorderPane pane && pane.getLeft() != null) {
            for (var node : descendants(pane.getLeft())) {
                if (node instanceof Button button) {
                    String text = button.getText().trim();
                    if (PAGES.containsKey(text)) {
                        button.setOnAction(e -> navigate((Stage) button.getScene().getWindow(), PAGES.get(text), text));
                    } else if (text.equalsIgnoreCase("Logout")) {
                        button.setOnAction(e -> {
                            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to logout?", ButtonType.OK, ButtonType.CANCEL);
                            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK)
                                navigate((Stage) button.getScene().getWindow(), "Login", "Login");
                        });
                    }
                }
            }
        }
        return root;
    }

    private static java.util.List<javafx.scene.Node> descendants(javafx.scene.Node node) {
        java.util.List<javafx.scene.Node> nodes = new java.util.ArrayList<>();
        nodes.add(node);
        if (node instanceof Parent parent) {
            for (var child : parent.getChildrenUnmodifiable()) nodes.addAll(descendants(child));
        }
        return nodes;
    }

    public static void navigate(Stage stage, String page, String title) {
        try {
            Parent root = load(page);
            if (page.equals("Login")) {
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.sizeToScene();
                stage.centerOnScreen();
            } else {
                stage.getScene().setRoot(root);
                stage.setResizable(true);
            }
            stage.setTitle("Library Management System - " + title);
        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Unable to open " + title + ": " + ex.getMessage()).showAndWait();
        }
    }
}
