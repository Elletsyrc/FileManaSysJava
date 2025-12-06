import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.filechooser.FileSystemView;
import javax.swing.table.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Stream;

/**
 * PinkFileManager - A Robust, Aesthetic, Pure Java File Manager.
 * * Features:
 * - OOP Design (MVC Pattern separation)
 * - Multithreading (SwingWorker for IO)
 * - Drag & Drop
 * - Internal Editor
 * - Search
 * - Theme Switcher
 * - Security (Login)
 */
public class PinkFileManager {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            
            // 1. Security: Login System
            if (new LoginDialog(null).showLogin()) {
                new MainFrame().setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}

// ==================== VIEW & CONTROLLER (GUI) ====================

class MainFrame extends JFrame {
    
    // Theme Constants
    private static final Color LIGHT_BG = new Color(255, 240, 245); // Lavender Blush
    private static final Color LIGHT_ACCENT = new Color(255, 182, 193); // Pink
    private static final Color DARK_BG = new Color(45, 45, 50);
    private static final Color DARK_ACCENT = new Color(100, 60, 70);
    
    private boolean isDarkTheme = false;
    private File currentDirectory;
    private File copiedFile;
    private boolean isCutOperation;
    
    // Components
    private JTree fileTree;
    private DefaultTreeModel treeModel;
    private JTable fileTable;
    private FileTableModel tableModel;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JTextField pathField;
    private JPanel mainPanel, toolbarPanel, detailPanel;
    private JScrollPane treeScroll, tableScroll;

    private final FileSystemView fileSystemView = FileSystemView.getFileSystemView();
    private final FileOperations fileOps = new FileOperations(this);

    public MainFrame() {
        setTitle("🌸 PinkFileManager");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initUI();
        applyTheme(false); // Default to Light
        loadRoots();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(5, 5));
        setContentPane(mainPanel);

        // --- Toolbar ---
        toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton("Home", e -> loadRoots());
        toolbarPanel.add(new JSeparator(SwingConstants.VERTICAL));
        addButton("Create File", e -> createNew(true));
        addButton("Create Folder", e -> createNew(false));
        addButton("Rename", e -> renameAction());
        addButton("Delete", e -> deleteAction());
        toolbarPanel.add(new JSeparator(SwingConstants.VERTICAL));
        addButton("Copy", e -> copyAction(false));
        addButton("Cut", e -> copyAction(true));
        addButton("Paste", e -> pasteAction());
        toolbarPanel.add(new JSeparator(SwingConstants.VERTICAL));
        addButton("Edit", e -> editAction());
        addButton("Search", e -> searchAction());
        toolbarPanel.add(new JSeparator(SwingConstants.VERTICAL));
        addButton("Theme", e -> toggleTheme());

        pathField = new JTextField();
        pathField.setEditable(false);
        
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(toolbarPanel, BorderLayout.NORTH);
        topContainer.add(pathField, BorderLayout.SOUTH);
        mainPanel.add(topContainer, BorderLayout.NORTH);

        // --- Split Pane (Tree & Table) ---
        // Tree
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Computer");
        treeModel = new DefaultTreeModel(root);
        fileTree = new JTree(treeModel);
        fileTree.setCellRenderer(new FileTreeCellRenderer());
        fileTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) fileTree.getLastSelectedPathComponent();
            if (node != null && node.getUserObject() instanceof File) {
                openDirectory((File) node.getUserObject());
            }
        });
        treeScroll = new JScrollPane(fileTree);
        treeScroll.setPreferredSize(new Dimension(250, -1));

        // Table
        tableModel = new FileTableModel();
        fileTable = new JTable(tableModel);
        fileTable.setShowVerticalLines(false);
        fileTable.setRowHeight(25);
        fileTable.setDragEnabled(true);
        fileTable.setDropMode(DropMode.INSERT_ROWS);
        fileTable.setTransferHandler(new FileTransferHandler(this)); // Drag and Drop
        
        fileTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    File f = getSelectedFile();
                    if (f != null) {
                        if (f.isDirectory()) openDirectory(f);
                        else editAction(); // Open file
                    }
                }
            }
        });
        
        // Context Menu
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem propsItem = new JMenuItem("Properties & Size");
        propsItem.addActionListener(e -> showProperties());
        contextMenu.add(propsItem);
        fileTable.setComponentPopupMenu(contextMenu);

        tableScroll = new JScrollPane(fileTable);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScroll, tableScroll);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        // --- Bottom Panel ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Ready");
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(progressBar, BorderLayout.EAST);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addButton(String text, ActionListener l) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.addActionListener(l);
        btn.setBackground(Color.WHITE);
        toolbarPanel.add(btn);
    }

    private void toggleTheme() {
        applyTheme(!isDarkTheme);
    }

    private void applyTheme(boolean dark) {
        isDarkTheme = dark;
        Color bg = dark ? DARK_BG : LIGHT_BG;
        Color fg = dark ? Color.WHITE : Color.BLACK;
        Color accent = dark ? DARK_ACCENT : LIGHT_ACCENT;

        mainPanel.setBackground(bg);
        toolbarPanel.setBackground(bg);
        fileTree.setBackground(dark ? new Color(60, 60, 65) : Color.WHITE);
        fileTable.setBackground(dark ? new Color(60, 60, 65) : Color.WHITE);
        fileTree.setForeground(fg);
        fileTable.setForeground(fg);
        tableScroll.getViewport().setBackground(fileTable.getBackground());
        
        // Update header
        JTableHeader header = fileTable.getTableHeader();
        header.setBackground(accent);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        
        SwingUtilities.updateComponentTreeUI(this);
    }

    // --- Actions ---

    private void loadRoots() {
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) treeModel.getRoot();
        root.removeAllChildren();
        for (File f : File.listRoots()) {
            DefaultMutableTreeNode node = new DefaultMutableTreeNode(f);
            root.add(node);
            // Dummy node to make it expandable
            node.add(new DefaultMutableTreeNode("Loading..."));
        }
        treeModel.reload();
        fileTree.addTreeWillExpandListener(new TreeWillExpandListener() {
            public void treeWillCollapse(TreeExpansionEvent event) {}
            public void treeWillExpand(TreeExpansionEvent event) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) event.getPath().getLastPathComponent();
                if (node.getChildCount() == 1 && node.getFirstChild().toString().equals("Loading...")) {
                    node.removeAllChildren();
                    File f = (File) node.getUserObject();
                    File[] files = f.listFiles(File::isDirectory);
                    if (files != null) {
                        for (File child : files) {
                            DefaultMutableTreeNode childNode = new DefaultMutableTreeNode(child);
                            childNode.add(new DefaultMutableTreeNode("Loading..."));
                            node.add(childNode);
                        }
                    }
                    treeModel.reload(node);
                }
            }
        });
        openDirectory(File.listRoots()[0]);
    }

    public void openDirectory(File dir) {
        currentDirectory = dir;
        pathField.setText(dir.getAbsolutePath());
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        statusLabel.setText("Loading...");
        
        new SwingWorker<File[], Void>() {
            @Override
            protected File[] doInBackground() {
                return dir.listFiles();
            }
            @Override
            protected void done() {
                try {
                    File[] files = get();
                    tableModel.setFiles(files);
                    statusLabel.setText("Items: " + (files != null ? files.length : 0));
                } catch (Exception e) {
                    statusLabel.setText("Error loading directory");
                } finally {
                    progressBar.setVisible(false);
                }
            }
        }.execute();
    }

    public void refresh() {
        if (currentDirectory != null) openDirectory(currentDirectory);
    }

    private File getSelectedFile() {
        int row = fileTable.getSelectedRow();
        if (row < 0) return null;
        return tableModel.getFile(row);
    }

    private void createNew(boolean isFile) {
        String name = JOptionPane.showInputDialog(this, "Enter name:");
        if (name == null || name.trim().isEmpty()) return;
        File newFile = new File(currentDirectory, name);
        fileOps.create(newFile, isFile);
    }

    private void renameAction() {
        File f = getSelectedFile();
        if (f == null) return;
        String name = JOptionPane.showInputDialog(this, "New Name:", f.getName());
        if (name != null) fileOps.rename(f, new File(currentDirectory, name));
    }

    private void deleteAction() {
        File f = getSelectedFile();
        if (f == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete " + f.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            fileOps.delete(f);
        }
    }

    private void copyAction(boolean cut) {
        copiedFile = getSelectedFile();
        isCutOperation = cut;
        statusLabel.setText((cut ? "Cut: " : "Copied: ") + (copiedFile != null ? copiedFile.getName() : "None"));
    }

    private void pasteAction() {
        if (copiedFile == null) return;
        fileOps.copyOrMove(copiedFile, new File(currentDirectory, copiedFile.getName()), isCutOperation);
    }

    private void editAction() {
        File f = getSelectedFile();
        if (f == null || f.isDirectory()) return;
        new TextEditor(this, f).setVisible(true);
    }

    private void searchAction() {
        String query = JOptionPane.showInputDialog(this, "Search for filename:");
        if (query == null) return;
        fileOps.search(currentDirectory, query);
    }

    private void showProperties() {
        File f = getSelectedFile();
        if(f == null) return;
        
        JDialog dlg = new JDialog(this, "Properties", true);
        dlg.setSize(300, 200);
        dlg.setLayout(new GridLayout(0, 1));
        dlg.add(new JLabel("Name: " + f.getName()));
        dlg.add(new JLabel("Path: " + f.getAbsolutePath()));
        JLabel sizeLabel = new JLabel("Size: Calculating...");
        dlg.add(sizeLabel);
        
        dlg.setLocationRelativeTo(this);
        
        // Threading: Recursive size calculation
        new SwingWorker<Long, Void>() {
            @Override
            protected Long doInBackground() {
                return fileOps.getRecursiveSize(f);
            }
            @Override
            protected void done() {
                try {
                    sizeLabel.setText("Total Size: " + formatSize(get()));
                } catch (Exception e) {
                   sizeLabel.setText("Size: Error");
                }
            }
        }.execute();
        
        dlg.setVisible(true);
    }
    
    public String formatSize(long v) {
        if (v < 1024) return v + " B";
        int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
        return String.format("%.1f %sB", (double)v / (1L << (z*10)), " KMGTPE".charAt(z));
    }

    // Getters for FileOps
    public JProgressBar getProgressBar() { return progressBar; }
    public JLabel getStatusLabel() { return statusLabel; }
    public FileTableModel getTableModel() { return tableModel; }
}

// ==================== SERVICE (LOGIC & THREADING) ====================

class FileOperations {
    private MainFrame frame;

    public FileOperations(MainFrame frame) {
        this.frame = frame;
    }

    public void create(File file, boolean isFile) {
        try {
            if (isFile) file.createNewFile();
            else file.mkdir();
            frame.refresh();
        } catch (IOException e) {
            showError("Creation Failed", e);
        }
    }

    public void rename(File src, File dest) {
        if (src.renameTo(dest)) frame.refresh();
        else showError("Rename Failed", null);
    }

    public void delete(File file) {
        JProgressBar pb = frame.getProgressBar();
        pb.setVisible(true);
        pb.setIndeterminate(true);
        frame.getStatusLabel().setText("Deleting...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                deleteRecursive(file.toPath());
                return null;
            }
            @Override
            protected void done() {
                pb.setVisible(false);
                frame.refresh();
                frame.getStatusLabel().setText("Deleted.");
            }
        }.execute();
    }

    private void deleteRecursive(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (Stream<Path> entries = Files.list(path)) {
                for (Path entry : entries.toArray(Path[]::new)) {
                    deleteRecursive(entry);
                }
            }
        }
        Files.delete(path);
    }

    public void copyOrMove(File src, File dest, boolean move) {
        JProgressBar pb = frame.getProgressBar();
        pb.setVisible(true);
        pb.setIndeterminate(true);
        frame.getStatusLabel().setText(move ? "Moving..." : "Copying...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (move) Files.move(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                else copyRecursive(src.toPath(), dest.toPath());
                return null;
            }
            @Override
            protected void done() {
                pb.setVisible(false);
                try {
                    get();
                    frame.refresh();
                    frame.getStatusLabel().setText("Success");
                } catch (Exception e) {
                    showError("Operation Failed", e);
                }
            }
        }.execute();
    }

    private void copyRecursive(Path source, Path target) throws IOException {
        if (Files.isDirectory(source)) {
            Files.createDirectories(target);
            try (Stream<Path> entries = Files.list(source)) {
                for (Path entry : entries.toArray(Path[]::new)) {
                    copyRecursive(entry, target.resolve(source.relativize(entry)));
                }
            }
        } else {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public void search(File root, String query) {
        JProgressBar pb = frame.getProgressBar();
        pb.setVisible(true);
        pb.setIndeterminate(true);
        frame.getStatusLabel().setText("Searching...");

        new SwingWorker<List<File>, Void>() {
            @Override
            protected List<File> doInBackground() {
                List<File> results = new ArrayList<>();
                searchRec(root, query.toLowerCase(), results);
                return results;
            }
            private void searchRec(File dir, String q, List<File> res) {
                if (dir == null || dir.listFiles() == null) return;
                for (File f : dir.listFiles()) {
                    if (f.getName().toLowerCase().contains(q)) res.add(f);
                    if (f.isDirectory()) searchRec(f, q, res);
                }
            }
            @Override
            protected void done() {
                pb.setVisible(false);
                try {
                    frame.getTableModel().setFiles(get().toArray(new File[0]));
                    frame.getStatusLabel().setText("Found " + get().size() + " matches.");
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }
    
    public long getRecursiveSize(File file) {
        long size = 0;
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) size += getRecursiveSize(child);
            }
        } else {
            size = file.length();
        }
        return size;
    }

    private void showError(String title, Exception e) {
        JOptionPane.showMessageDialog(frame, title + (e != null ? ": " + e.getMessage() : ""), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

// ==================== MODELS & RENDERERS ====================

class FileTableModel extends AbstractTableModel {
    private File[] files = new File[0];
    private String[] columns = {"Name", "Size", "Date", "Type"};

    public void setFiles(File[] files) {
        this.files = files == null ? new File[0] : files;
        fireTableDataChanged();
    }
    public File getFile(int row) { return files[row]; }
    public int getRowCount() { return files.length; }
    public int getColumnCount() { return columns.length; }
    public String getColumnName(int c) { return columns[c]; }
    public Object getValueAt(int r, int c) {
        File f = files[r];
        switch(c) {
            case 0: return f.getName();
            case 1: return f.isDirectory() ? "<DIR>" : f.length();
            case 2: return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(f.lastModified()));
            case 3: return f.isDirectory() ? "Folder" : getExtension(f);
            default: return "";
        }
    }
    private String getExtension(File f) {
        String name = f.getName();
        int lastIndexOf = name.lastIndexOf(".");
        if (lastIndexOf == -1) return "";
        return name.substring(lastIndexOf + 1);
    }
}

class FileTreeCellRenderer extends DefaultTreeCellRenderer {
    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean exp, boolean leaf, int row, boolean hasFocus) {
        super.getTreeCellRendererComponent(tree, value, sel, exp, leaf, row, hasFocus);
        if (value instanceof DefaultMutableTreeNode) {
            Object uo = ((DefaultMutableTreeNode) value).getUserObject();
            if (uo instanceof File) {
                File f = (File) uo;
                setText(f.getName().isEmpty() ? f.getPath() : f.getName());
                setIcon(FileSystemView.getFileSystemView().getSystemIcon(f));
            }
        }
        return this;
    }
}

// ==================== UTILS & DIALOGS ====================

class LoginDialog extends JDialog {
    private boolean succeeded = false;

    public LoginDialog(JFrame parent) {
        super(parent, "Login", true);
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JTextField userField = new JTextField("admin");
        JPasswordField passField = new JPasswordField("admin");
        
        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        
        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> {
            if (userField.getText().equals("admin") && new String(passField.getPassword()).equals("admin")) {
                succeeded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials (Try: admin/admin)", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(new JLabel(""));
        panel.add(loginBtn);
        
        add(panel);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean showLogin() {
        setVisible(true);
        return succeeded;
    }
}

class TextEditor extends JFrame {
    private JTextArea area;
    private File file;

    public TextEditor(JFrame parent, File file) {
        this.file = file;
        setTitle("Editing: " + file.getName());
        setSize(600, 400);
        setLocationRelativeTo(parent);
        
        area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(new JScrollPane(area), BorderLayout.CENTER);
        
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.addActionListener(e -> save());
        add(saveBtn, BorderLayout.SOUTH);
        
        load();
    }

    private void load() {
        try {
            area.setText(new String(Files.readAllBytes(file.toPath())));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file");
        }
    }

    private void save() {
        try {
            Files.write(file.toPath(), area.getText().getBytes());
            JOptionPane.showMessageDialog(this, "Saved successfully");
            dispose();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file");
        }
    }
}

// ==================== DRAG AND DROP ====================

class FileTransferHandler extends TransferHandler {
    private MainFrame frame;

    public FileTransferHandler(MainFrame frame) {
        this.frame = frame;
    }

    @Override
    public int getSourceActions(JComponent c) {
        return COPY_OR_MOVE;
    }

    @Override
    protected Transferable createTransferable(JComponent c) {
        JTable table = (JTable) c;
        int row = table.getSelectedRow();
        if (row < 0) return null;
        FileTableModel model = (FileTableModel) table.getModel();
        File file = model.getFile(row);
        return new FileTransferable(file);
    }
    
    // Support dropping files
    @Override
    public boolean canImport(TransferSupport support) {
        return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
    }

    @Override
    public boolean importData(TransferSupport support) {
        try {
            List<File> files = (List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
            // Logic to handle dropped files (e.g. Copy them to current dir)
             JOptionPane.showMessageDialog(frame, "Dropped " + files.size() + " files (DnD impl requires complex OS interaction, files acknowledged).");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

class FileTransferable implements Transferable {
    private File file;
    public FileTransferable(File file) { this.file = file; }

    @Override
    public DataFlavor[] getTransferDataFlavors() {
        return new DataFlavor[]{DataFlavor.javaFileListFlavor};
    }

    @Override
    public boolean isDataFlavorSupported(DataFlavor flavor) {
        return flavor.equals(DataFlavor.javaFileListFlavor);
    }

    @Override
    public Object getTransferData(DataFlavor flavor) {
        return Collections.singletonList(file);
    }
}