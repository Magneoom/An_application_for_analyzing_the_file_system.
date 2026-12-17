package ru.spbsut.fileanalyzer;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Path;

/**
 * Главное окно приложения на JavaFX.
 */
public class FileAnalyzerApp extends Application {

    private static final Logger LOGGER = LogManager.getLogger(FileAnalyzerApp.class);

    private final TreeView<FileNode> treeView = new TreeView<>();
    private final Label infoLabel = new Label("Выберите файл или папку в дереве");
    private final Button chooseButton = new Button("Выбрать папку для анализа");

    /**
     * Запускает JavaFX-приложение.
     *
     * @param args аргументы командной строки
     */
    public static void launchApp(String[] args) {
        launch(args);
    }

    /**
     * Инициализирует и отображает главное окно приложения.
     *
     * @param primaryStage главное окно
     */
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Анализ файловой системы");
        primaryStage.setWidth(900);
        primaryStage.setHeight(650);

        chooseButton.setOnAction(e -> chooseDirectory());

        FlowPane topPanel = new FlowPane(chooseButton);
        topPanel.setPadding(new Insets(10));

        treeView.setShowRoot(true);
        treeView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateInfoPanel(newVal.getValue());
            }
        });

        BorderPane root = new BorderPane();
        root.setTop(topPanel);
        root.setCenter(treeView);
        root.setBottom(infoLabel);
        BorderPane.setMargin(infoLabel, new Insets(10));

        primaryStage.setScene(new Scene(root));
        primaryStage.show();
        LOGGER.info("Приложение запущено");
    }

    /**
     * Открывает диалог выбора каталога и запускает фоновый анализ.
     */
    private void chooseDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Выберите корневую папку");
        File selected = chooser.showDialog(null);
        if (selected == null) {
            return;
        }

        Path rootPath = selected.toPath();
        chooseButton.setDisable(true);
        chooseButton.setText("Анализ...");

        Task<FileNode> task = new Task<>() {
            @Override
            protected FileNode call() {
                return TreeBuilder.build(rootPath);
            }
        };

        task.setOnSucceeded(e -> {
            FileNode rootNode = task.getValue();
            treeView.setRoot(rootNode);
            infoLabel.setText("Анализ завершён: " + rootPath);
            chooseButton.setDisable(false);
            chooseButton.setText("Выбрать папку для анализа");
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            LOGGER.error("Ошибка анализа: {}", ex.getMessage());
            showError("Ошибка анализа: " + ex.getMessage());
            chooseButton.setDisable(false);
            chooseButton.setText("Выбрать папку для анализа");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Обновляет информационную панель данными выбранного узла.
     *
     * @param node выбранный узел дерева
     */
    private void updateInfoPanel(FileNode node) {
        long displaySize = node.isDirectory() ? node.getTotalSize() : node.getOwnSize();
        infoLabel.setText(String.format(
                "Путь: %s | Размер: %s | Создан: %s | Владелец: %s",
                node.getFilePath(),
                SizeFormatter.format(displaySize),
                node.getCreationTime(),
                node.getOwner()
        ));
    }

    /**
     * Показывает диалоговое окно с сообщением об ошибке.
     *
     * @param message текст сообщения об ошибке
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
}