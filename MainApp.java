package Lab4;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.Timestamp;
import java.util.List;

public class MainApp extends Application {

    private final DatabaseManager db = new DatabaseManager();
    private TableView<FileModel> table;
    private TextField tfName, tfSize, tfType, tfSearch;
    private FileModel selectedFile;

    @Override
    public void start(Stage stage) {
        // === Поля вводу ===
        tfName = new TextField(); tfName.setPromptText("Назва файлу");
        tfSize = new TextField(); tfSize.setPromptText("Розмір (байти)");
        tfType = new TextField(); tfType.setPromptText("Тип (pdf, jpg...)");
        tfSearch = new TextField(); tfSearch.setPromptText("Пошук за назвою");

        Button btnAdd = new Button("Додати");
        Button btnEdit = new Button("Редагувати");
        Button btnDelete = new Button("Видалити");
        Button btnSearch = new Button("Знайти");
        Button btnRefresh = new Button("Оновити");

        // === Таблиця ===
        table = new TableView<>();

        TableColumn<FileModel, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<FileModel, String> colName = new TableColumn<>("Назва");
        colName.setCellValueFactory(new PropertyValueFactory<>("filename"));

        TableColumn<FileModel, Long> colSize = new TableColumn<>("Розмір (Б)");
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));

        TableColumn<FileModel, String> colType = new TableColumn<>("Тип");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<FileModel, Timestamp> colDate = new TableColumn<>("Завантажено");
        colDate.setCellValueFactory(new PropertyValueFactory<>("uploadedAt"));
        colDate.setCellFactory(column -> new TableCell<FileModel, Timestamp>() {
            @Override
            protected void updateItem(Timestamp item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toLocalDateTime()
                            .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
                }
            }
        });

        table.getColumns().addAll(colId, colName, colSize, colType, colDate);

        // === Вибір рядка ===
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            selectedFile = selected;
            if (selected != null) {
                tfName.setText(selected.getFilename());
                tfSize.setText(String.valueOf(selected.getSize()));
                tfType.setText(selected.getType());
            }
        });

        // === Дії ===
        btnAdd.setOnAction(e -> addFile());
        btnEdit.setOnAction(e -> editFile());
        btnDelete.setOnAction(e -> deleteFile());
        btnSearch.setOnAction(e -> search());
        btnRefresh.setOnAction(e -> loadFiles());

        // === Макет ===
        GridPane inputPane = new GridPane();
        inputPane.setHgap(10); inputPane.setVgap(10);
        inputPane.addRow(0, new Label("Назва:"), tfName);
        inputPane.addRow(1, new Label("Розмір:"), tfSize);
        inputPane.addRow(2, new Label("Тип:"), tfType);
        inputPane.addRow(3, btnAdd, btnEdit, btnDelete);

        GridPane searchPane = new GridPane();
        searchPane.setHgap(10); searchPane.setVgap(10);
        searchPane.addRow(0, new Label("Пошук:"), tfSearch, btnSearch);

        VBox root = new VBox(10,
                new Label("Управління файлами"),
                inputPane,
                searchPane,
                btnRefresh,
                table
        );
        root.setPadding(new Insets(15));

        loadFiles();
        stage.setScene(new Scene(root, 850, 650));
        stage.setTitle("Лаб 4 – Варіант 11 – JDBC + JavaFX");
        stage.show();
    }

    // === ДОДАВАННЯ ===
    private void addFile() {
        try {
            String name = tfName.getText().trim();
            String sizeText = tfSize.getText().trim();
            String type = tfType.getText().trim();

            // 1. Перевірка: усі поля заповнені
            if (name.isEmpty() || sizeText.isEmpty() || type.isEmpty()) {
                throw new IllegalArgumentException("Заповніть усі поля!");
            }

            // 2. Перевірка: розмір — додатнє число
            long size;
            try {
                size = Long.parseLong(sizeText);
                if (size <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Розмір має бути додатнім числом!");
            }

            // 3. Перевірка: тип — не містить цифр
            if (type.matches(".*\\d.*")) {
                throw new IllegalArgumentException("Тип не може містити цифри!");
            }

            // 4. Перевірка: довжина типу
            if (type.length() > 10) {
                throw new IllegalArgumentException("Тип занадто довгий (макс. 10 символів)!");
            }

            FileModel file = new FileModel(name, size, type);
            db.addFile(file);
            clearInput();
            loadFiles();

        } catch (IllegalArgumentException e) {
            Utils.showError(e.getMessage());
        } catch (Exception e) {
            Utils.showError("Помилка додавання: " + e.getMessage());
        }
    }

    // === РЕДАГУВАННЯ ===
    private void editFile() {
        if (selectedFile == null) {
            Utils.showError("Виберіть файл для редагування!");
            return;
        }
        try {
            String name = tfName.getText().trim();
            String sizeText = tfSize.getText().trim();
            String type = tfType.getText().trim();

            if (name.isEmpty() || sizeText.isEmpty() || type.isEmpty()) {
                throw new IllegalArgumentException("Заповніть усі поля!");
            }

            long size = Long.parseLong(sizeText);
            if (size <= 0) throw new IllegalArgumentException("Розмір має бути додатнім!");

            if (type.matches(".*\\d.*")) {
                throw new IllegalArgumentException("Тип не може містити цифри!");
            }
            if (type.length() > 10) {
                throw new IllegalArgumentException("Тип занадто довгий!");
            }

            selectedFile.setFilename(name);
            selectedFile.setSize(size);
            selectedFile.setType(type);
            db.updateFile(selectedFile);
            clearInput();
            loadFiles();

        } catch (IllegalArgumentException e) {
            Utils.showError(e.getMessage());
        } catch (Exception e) {
            Utils.showError("Помилка редагування: " + e.getMessage());
        }
    }

    // === ВИДАЛЕННЯ ===
    private void deleteFile() {
        if (selectedFile == null) {
            Utils.showError("Виберіть файл для видалення!");
            return;
        }
        try {
            db.deleteFile(selectedFile.getId());
            clearInput();
            loadFiles();
        } catch (Exception e) {
            Utils.showError("Помилка видалення: " + e.getMessage());
        }
    }

    // === ПОШУК ===
    private void search() {
        try {
            List<FileModel> files = db.searchByName(tfSearch.getText().trim());
            table.setItems(FXCollections.observableArrayList(files));
        } catch (Exception e) {
            Utils.showError("Помилка пошуку: " + e.getMessage());
        }
    }

    // === ЗАВАНТАЖЕННЯ ===
    private void loadFiles() {
        try {
            List<FileModel> files = db.getAllFiles();
            table.setItems(FXCollections.observableArrayList(files));
        } catch (Exception e) {
            Utils.showError("Помилка завантаження: " + e.getMessage());
        }
    }

    // === ОЧИЩЕННЯ ===
    private void clearInput() {
        tfName.clear();
        tfSize.clear();
        tfType.clear();
        tfSearch.clear();
        selectedFile = null;
        table.getSelectionModel().clearSelection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}