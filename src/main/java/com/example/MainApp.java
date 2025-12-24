package com.example;

import com.example.dao.ItemDAO;
import com.example.entity.Item;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
    
    private ItemDAO itemDAO;
    private ListView<Item> itemListView;
    private TextField nameTextField;
    private TextField priceTextField;
    private Button editButton;
    private Button deleteButton;
    private Button updateButton;
    private Button cancelButton;
    private Item selectedItem;
    
    @Override
    public void start(Stage primaryStage) {
        itemDAO = new ItemDAO();
        
        primaryStage.setTitle("Item Management - Edit/Update");
        primaryStage.setWidth(800);
        primaryStage.setHeight(600);
        
        // Create UI
        BorderPane root = createUI();
        
        // Create scene and show
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Load items on startup
        loadItems();
    }
    
    private BorderPane createUI() {
        BorderPane root = new BorderPane();
        
        // Left side - Item List
        VBox leftPanel = createLeftPanel();
        
        // Right side - Edit Form
        VBox rightPanel = createRightPanel();
        
        // Top - Title
        VBox topPanel = createTopPanel();
        
        root.setTop(topPanel);
        root.setLeft(leftPanel);
        root.setRight(rightPanel);
        
        return root;
    }
    
    private VBox createTopPanel() {
        VBox vbox = new VBox();
        vbox.setPadding(new Insets(10));
        vbox.setStyle("-fx-background-color: #f0f0f0;");
        
        Label title = new Label("Item Management System - Edit/Update");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        vbox.getChildren().add(title);
        
        return vbox;
    }
    
    private VBox createLeftPanel() {
        VBox vbox = new VBox();
        vbox.setPadding(new Insets(10));
        vbox.setSpacing(10);
        vbox.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1;");
        
        Label titleLabel = new Label("Item List");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        
        itemListView = new ListView<>();
        itemListView.setPrefHeight(500);
        
        // Handle item selection
        itemListView.setOnMouseClicked(event -> {
            Item item = itemListView.getSelectionModel().getSelectedItem();
            if (item != null) {
                selectedItem = item;
                displayItemDetails(item);
                editButton.setDisable(false);
                deleteButton.setDisable(false);
            }
        });
        
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(5);
        
        Button addButton = new Button("Add New");
        addButton.setPrefWidth(80);
        addButton.setOnAction(e -> showAddDialog());
        
        editButton = new Button("Edit");
        editButton.setPrefWidth(80);
        editButton.setDisable(true);
        editButton.setOnAction(e -> enableEditMode());
        
        deleteButton = new Button("Delete");
        deleteButton.setPrefWidth(80);
        deleteButton.setDisable(true);
        deleteButton.setOnAction(e -> deleteSelectedItem());
        
        Button refreshButton = new Button("Refresh");
        refreshButton.setPrefWidth(80);
        refreshButton.setOnAction(e -> loadItems());
        
        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);
        
        vbox.getChildren().addAll(titleLabel, itemListView, buttonBox);
        
        return vbox;
    }
    
    private VBox createRightPanel() {
        VBox vbox = new VBox();
        vbox.setPadding(new Insets(10));
        vbox.setSpacing(10);
        vbox.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1;");
        
        Label titleLabel = new Label("Item Details");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        
        // ID (Read-only)
        VBox idBox = new VBox(3);
        Label idLabel = new Label("ID:");
        TextField idTextField = new TextField();
        idTextField.setEditable(false);
        idTextField.setPrefWidth(250);
        idBox.getChildren().addAll(idLabel, idTextField);
        
        // Name
        VBox nameBox = new VBox(3);
        Label nameLabel = new Label("Name:");
        nameTextField = new TextField();
        nameTextField.setEditable(false);
        nameTextField.setPrefWidth(250);
        nameBox.getChildren().addAll(nameLabel, nameTextField);
        
        // Price
        VBox priceBox = new VBox(3);
        Label priceLabel = new Label("Price:");
        priceTextField = new TextField();
        priceTextField.setEditable(false);
        priceTextField.setPrefWidth(250);
        priceBox.getChildren().addAll(priceLabel, priceTextField);
        
        // Buttons
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(5);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        
        updateButton = new Button("Save Changes");
        updateButton.setPrefWidth(120);
        updateButton.setDisable(true);
        updateButton.setStyle("-fx-font-size: 12; -fx-padding: 8;");
        updateButton.setOnAction(e -> saveChanges(idTextField));
        
        cancelButton = new Button("Cancel");
        cancelButton.setPrefWidth(120);
        cancelButton.setDisable(true);
        cancelButton.setStyle("-fx-font-size: 12; -fx-padding: 8;");
        cancelButton.setOnAction(e -> cancelEdit());
        
        buttonBox.getChildren().addAll(updateButton, cancelButton);
        
        vbox.getChildren().addAll(
                titleLabel,
                idBox,
                nameBox,
                priceBox,
                new Separator(),
                buttonBox
        );
        
        // Store reference to idTextField for later use
        vbox.setUserData(idTextField);
        
        return vbox;
    }
    
    private void loadItems() {
        try {
            java.util.List<Item> items = itemDAO.getAllItems();
            itemListView.getItems().clear();
            itemListView.getItems().addAll(items);
            clearEditForm();
            editButton.setDisable(true);
            deleteButton.setDisable(true);
        } catch (Exception e) {
            showAlert("Error", "Failed to load items: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void displayItemDetails(Item item) {
        if (item != null) {
            VBox rightPanel = (VBox) ((BorderPane) itemListView.getScene().getRoot()).getRight();
            TextField idTextField = (TextField) rightPanel.getUserData();
            idTextField.setText(item.getId().toString());
            nameTextField.setText(item.getName());
            priceTextField.setText(item.getPrice().toString());
            updateButton.setDisable(true);
            cancelButton.setDisable(true);
            nameTextField.setEditable(false);
            priceTextField.setEditable(false);
        }
    }
    
    private void enableEditMode() {
        nameTextField.setEditable(true);
        priceTextField.setEditable(true);
        updateButton.setDisable(false);
        cancelButton.setDisable(false);
        nameTextField.requestFocus();
    }
    
    private void saveChanges(TextField idTextField) {
        try {
            if (nameTextField.getText().trim().isEmpty()) {
                showAlert("Validation", "Name cannot be empty!", Alert.AlertType.WARNING);
                return;
            }
            
            if (priceTextField.getText().trim().isEmpty()) {
                showAlert("Validation", "Price cannot be empty!", Alert.AlertType.WARNING);
                return;
            }
            
            try {
                Float price = Float.parseFloat(priceTextField.getText());
                if (price < 0) {
                    showAlert("Validation", "Price cannot be negative!", Alert.AlertType.WARNING);
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Validation", "Price must be a valid number!", Alert.AlertType.WARNING);
                return;
            }
            
            Integer id = Integer.parseInt(idTextField.getText());
            Item item = new Item(id, nameTextField.getText(), Float.parseFloat(priceTextField.getText()));
            itemDAO.updateItem(item);
            
            showAlert("Success", "Item updated successfully!", Alert.AlertType.INFORMATION);
            loadItems();
            clearEditForm();
        } catch (Exception e) {
            showAlert("Error", "Failed to update item: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void cancelEdit() {
        if (selectedItem != null) {
            displayItemDetails(selectedItem);
        } else {
            clearEditForm();
        }
    }
    
    private void clearEditForm() {
        VBox rightPanel = (VBox) ((BorderPane) itemListView.getScene().getRoot()).getRight();
        TextField idTextField = (TextField) rightPanel.getUserData();
        idTextField.clear();
        nameTextField.clear();
        priceTextField.clear();
        nameTextField.setEditable(false);
        priceTextField.setEditable(false);
        updateButton.setDisable(true);
        cancelButton.setDisable(true);
        selectedItem = null;
    }
    
    private void deleteSelectedItem() {
        if (selectedItem != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Item");
            alert.setContentText("Are you sure you want to delete this item?");
            
            if (alert.showAndWait().get() == ButtonType.OK) {
                try {
                    itemDAO.deleteItem(selectedItem.getId());
                    showAlert("Success", "Item deleted successfully!", Alert.AlertType.INFORMATION);
                    loadItems();
                } catch (Exception e) {
                    showAlert("Error", "Failed to delete item: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        }
    }
    
    private void showAddDialog() {
        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Add New Item");
        dialog.setHeaderText("Add a new item to the database");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nameField = new TextField();
        nameField.setPromptText("Enter item name");
        TextField priceField = new TextField();
        priceField.setPromptText("Enter price");
        
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Price:"), 0, 1);
        grid.add(priceField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Validation", "Name cannot be empty!", Alert.AlertType.WARNING);
                    return null;
                }
                try {
                    Float price = Float.parseFloat(priceField.getText());
                    if (price < 0) {
                        showAlert("Validation", "Price cannot be negative!", Alert.AlertType.WARNING);
                        return null;
                    }
                    return new Item(nameField.getText(), price);
                } catch (NumberFormatException e) {
                    showAlert("Validation", "Price must be a valid number!", Alert.AlertType.WARNING);
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(item -> {
            try {
                itemDAO.saveItem(item);
                showAlert("Success", "Item added successfully!", Alert.AlertType.INFORMATION);
                loadItems();
            } catch (Exception e) {
                showAlert("Error", "Failed to add item: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @Override
    public void stop() throws Exception {
        super.stop();
        // Close Hibernate session factory
        com.example.util.HibernateUtil.shutdown();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
