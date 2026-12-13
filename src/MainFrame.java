import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.nio.file.Path;

public class MainFrame extends JFrame {
    private final JTree tree;
    private final JLabel infoLabel;
    private final JButton chooseButton;

    public MainFrame() {
        setTitle("Анализ файловой системы");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        chooseButton = new JButton("Выбрать папку для анализа");
        chooseButton.addActionListener(e -> chooseAndBuildTree());

        infoLabel = new JLabel("Выберите файл или папку в дереве");
        infoLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tree = new JTree();
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        tree.addTreeSelectionListener(e -> updateInfoPanel());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(chooseButton);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(tree), BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);
    }

    private void chooseAndBuildTree() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Выберите корневую папку");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path root = chooser.getSelectedFile().toPath();
            chooseButton.setEnabled(false);
            chooseButton.setText("Анализ...");

            new SwingWorker<FileNode, Void>() {
                @Override
                protected FileNode doInBackground() {
                    return TreeBuilder.build(root);
                }

                @Override
                protected void done() {
                    try {
                        FileNode rootNode = get();
                        tree.setModel(new DefaultTreeModel(rootNode));
                        infoLabel.setText("Анализ завершён: " + root);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Ошибка: " + ex.getMessage());
                    } finally {
                        chooseButton.setEnabled(true);
                        chooseButton.setText("Выбрать папку для анализа");
                    }
                }
            }.execute();
        }
    }

    private void updateInfoPanel() {
        Object selected = tree.getLastSelectedPathComponent();
        if (!(selected instanceof FileNode node)) {
            infoLabel.setText("Узел не выбран");
            return;
        }
        Path path = node.getFilePath();
        FileAttributes attrs = FileAttributes.read(path);
        infoLabel.setText(String.format(
                "Путь: %s | Размер: %s | Создан: %s | Владелец: %s",
                path,
                formatSize(attrs.getSize()),
                attrs.getCreationTime(),
                attrs.getOwner()
        ));
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " Б";
        if (bytes < 1024 * 1024) return String.format("%.1f КБ", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f МБ", bytes / (1024.0 * 1024));
        return String.format("%.1f ГБ", bytes / (1024.0 * 1024 * 1024));
    }
}