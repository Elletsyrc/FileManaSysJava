import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.security.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.*;
import java.util.zip.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** PinkFileManager - created by Crystelle Villanueva. Java 11+. */
public class PinkFileManager extends JFrame {
    static final Color PINK = new Color(252, 221, 230), ROSE = new Color(240, 180, 198),
            SAGE = new Color(201, 214, 184), BEIGE = new Color(241, 243, 228), INK = new Color(74, 64, 60);
    static final Path HOME = Paths.get(System.getProperty("user.home")), VAULT = HOME.resolve(".pinkvault");
    static final byte[] MAGIC = {'P', 'F', 'M', '1'};

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private JPanel manager;
    private boolean sageMode, unlocked, busy, searching;
    private Path current = HOME;
    private List<Path> clipboard = new ArrayList<>(), shown = new ArrayList<>();
    private boolean cut;
    private JTable table;
    private JTextField pathField;
    private JLabel status;
    private JProgressBar progress;

    private final AbstractTableModel model = new AbstractTableModel() {
        final String[] cols = {"Name", "Size", "Modified", "Type", "Location"};
        public int getRowCount() { return shown.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Object getValueAt(int r, int c) {
            Path p = shown.get(r);
            File f = p.toFile();
            String n = f.getName();
            if (c == 0) return n;
            if (c == 1) return f.isDirectory() ? "-" : size(f.length());
            if (c == 2) return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(f.lastModified());
            if (c == 3) return f.isDirectory() ? "Folder" : n.contains(".") ? n.substring(n.lastIndexOf('.') + 1).toUpperCase() : "File";
            return String.valueOf(p.getParent());
        }
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
            UIManager.put("OptionPane.background", BEIGE);
            UIManager.put("Panel.background", BEIGE);
            new PinkFileManager().setVisible(true);
        });
    }

    PinkFileManager() {
        super("PinkFileManager");
        setSize(1180, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (!busy || confirm("A task is still running. Exit anyway?")) System.exit(0);
            }
        });
        root.add(landing(), "home");
        setContentPane(root);
    }

    // ---------- Landing page ----------
    private JPanel landing() {
        JPanel page = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, PINK, getWidth(), getHeight(), SAGE));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 30, 10, 30);
        page.add(label("\u273F PinkFileManager \u273F", 46, Font.BOLD), c);
        page.add(label("A soft, simple and secure home for your files.", 18, Font.ITALIC), c);
        JPanel row = new JPanel(new GridLayout(1, 3, 18, 0));
        row.setOpaque(false);
        row.add(card("Its purpose", "Create, read, update and delete files and folders, then encrypt, hide, zip and extract them in one place."));
        row.add(card("Who it's for", "Students, creatives and everyday computer users who want an easy, pretty way to organize their work."));
        row.add(card("Why it was created", "To show that file management can be friendly and lovely to look at while still keeping private files protected."));
        page.add(row, c);
        page.add(button("Open File Manager", e -> login()), c);
        page.add(label("Created by Crystelle Villanueva", 15, Font.BOLD), c);
        return page;
    }

    private JLabel label(String text, int size, int style) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font(Font.SERIF, style, size));
        l.setForeground(INK);
        return l;
    }

    private JComponent card(String title, String body) {
        JLabel l = new JLabel("<html><div style='width:180px;text-align:center'><h2>" + title + "</h2>" + body + "</div></html>");
        l.setOpaque(true);
        l.setBackground(BEIGE);
        l.setForeground(INK);
        l.setVerticalAlignment(SwingConstants.TOP);
        l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ROSE, 2, true),
                BorderFactory.createEmptyBorder(8, 12, 18, 12)));
        return l;
    }

    private JButton button(String text, ActionListener action) {
        JButton b = new JButton(text);
        b.setBackground(sageMode ? SAGE : ROSE);
        b.setForeground(INK);
        b.setFocusPainted(false);
        b.addActionListener(action);
        return b;
    }

    private void login() {
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] form = {"Username (demo: admin)", user, "Password (demo: admin)", pass};
        if (JOptionPane.showConfirmDialog(this, form, "Login", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (!user.getText().equals("admin") || !new String(pass.getPassword()).equals("admin")) { info("Wrong username or password."); return; }
        showManager();
    }

    // ---------- Manager screen ----------
    private void showManager() {
        if (manager != null) root.remove(manager);
        Color main = sageMode ? SAGE : PINK;
        manager = new JPanel(new BorderLayout(6, 6));
        manager.setBackground(main);

        JPanel bar = new JPanel(new GridLayout(0, 8, 5, 5));
        bar.setBackground(main);
        String[] names = {"Landing Page", "Home", "Up", "Refresh", "New File", "New Folder", "Open / Edit", "Rename",
                "Delete", "Copy", "Cut", "Paste", "Search", "Properties", "Compress ZIP", "Extract ZIP",
                "Encrypt", "Decrypt", "Hide", "Open Vault", "Unhide", "Theme"};
        Runnable[] actions = {() -> cards.show(root, "home"), () -> open(HOME), this::up, this::refresh,
                () -> create(false), () -> create(true), this::edit, this::rename,
                this::delete, () -> copy(false), () -> copy(true), this::paste, this::search, this::properties, this::zip, this::unzip,
                this::encrypt, this::decrypt, this::hideItems, this::openVault, this::unhide,
                () -> { sageMode = !sageMode; showManager(); }};
        for (int i = 0; i < names.length; i++) {
            Runnable r = actions[i];
            bar.add(button(names[i], e -> {
                if (busy) info("Please wait for the current task to finish.");
                else r.run();
            }));
        }
        pathField = new JTextField();
        pathField.addActionListener(e -> {
            Path p = Paths.get(pathField.getText().trim()).toAbsolutePath().normalize();
            if (Files.isDirectory(p) && !p.startsWith(VAULT)) open(p);
            else info("Folder not found.");
        });
        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.setBackground(main);
        top.add(bar);
        top.add(pathField, BorderLayout.SOUTH);
        manager.add(top, BorderLayout.NORTH);

        DefaultMutableTreeNode computer = new DefaultMutableTreeNode("Computer");
        computer.add(node(HOME.toFile()));
        for (File f : File.listRoots()) computer.add(node(f));
        JTree tree = new JTree(computer);
        tree.setBackground(BEIGE);
        DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
        renderer.setBackgroundNonSelectionColor(BEIGE);
        renderer.setBackgroundSelectionColor(ROSE);
        tree.setCellRenderer(renderer);
        tree.addTreeWillExpandListener(new TreeWillExpandListener() {
            public void treeWillCollapse(TreeExpansionEvent e) {}
            public void treeWillExpand(TreeExpansionEvent e) {
                DefaultMutableTreeNode n = (DefaultMutableTreeNode) e.getPath().getLastPathComponent();
                if (!(n.getUserObject() instanceof Folder)) return;
                n.removeAllChildren();
                File[] kids = ((Folder) n.getUserObject()).file.listFiles(File::isDirectory);
                if (kids != null) for (File k : kids) if (!k.toPath().equals(VAULT)) n.add(node(k));
                ((DefaultTreeModel) tree.getModel()).nodeStructureChanged(n);
            }
        });
        tree.addTreeSelectionListener(e -> {
            Object o = ((DefaultMutableTreeNode) e.getPath().getLastPathComponent()).getUserObject();
            if (o instanceof Folder) open(((Folder) o).file.toPath());
        });

        table = new JTable(model);
        table.setRowHeight(26);
        table.setBackground(BEIGE);
        table.setSelectionBackground(ROSE);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setBackground(sageMode ? PINK : SAGE);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && !busy) edit();
            }
        });
        table.setDragEnabled(true);
        table.setTransferHandler(new TransferHandler() {
            public int getSourceActions(JComponent c) { return COPY; }
            protected Transferable createTransferable(JComponent c) {
                List<File> files = selected().stream().map(Path::toFile).collect(Collectors.toList());
                return new Transferable() {
                    public DataFlavor[] getTransferDataFlavors() { return new DataFlavor[]{DataFlavor.javaFileListFlavor}; }
                    public boolean isDataFlavorSupported(DataFlavor f) { return f.equals(DataFlavor.javaFileListFlavor); }
                    public Object getTransferData(DataFlavor f) { return files; }
                };
            }
            public boolean canImport(TransferSupport s) { return s.isDrop() && s.isDataFlavorSupported(DataFlavor.javaFileListFlavor); }
            public boolean importData(TransferSupport s) {
                try {
                    List<?> list = (List<?>) s.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    Path dest = current;
                    List<Path> in = list.stream().map(o -> ((File) o).toPath()).filter(p -> !dest.equals(p.getParent())).collect(Collectors.toList());
                    if (busy || in.isEmpty()) return false;
                    run("Copying dropped files", () -> { for (Path p : in) transfer(p, dest, false); });
                    return true;
                } catch (Exception ex) { return false; }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tree), new JScrollPane(table));
        split.setDividerLocation(230);
        manager.add(split);
        status = new JLabel("Ready");
        progress = new JProgressBar();
        progress.setVisible(false);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(main);
        bottom.add(status);
        bottom.add(progress, BorderLayout.EAST);
        manager.add(bottom, BorderLayout.SOUTH);

        root.add(manager, "files");
        cards.show(root, "files");
        root.revalidate();
        open(current);
    }

    static class Folder {
        final File file;
        Folder(File f) { file = f; }
        public String toString() { return file.getName().isEmpty() ? file.getPath() : file.getName(); }
    }

    private DefaultMutableTreeNode node(File f) {
        DefaultMutableTreeNode n = new DefaultMutableTreeNode(new Folder(f));
        n.add(new DefaultMutableTreeNode("..."));
        return n;
    }

    // ---------- Navigation ----------
    private void open(Path dir) {
        try (Stream<Path> s = Files.list(dir)) {
            List<Path> list = s.filter(p -> !p.equals(VAULT))
                    .filter(p -> !dir.equals(VAULT) || !p.getFileName().toString().startsWith(".pfm-"))
                    .sorted(Comparator.comparing((Path p) -> !Files.isDirectory(p)).thenComparing(p -> p.getFileName().toString().toLowerCase()))
                    .collect(Collectors.toList());
            current = dir;
            searching = false;
            shown = list;
            model.fireTableDataChanged();
            pathField.setText(dir.equals(VAULT) ? "Secret Vault" : dir.toString());
            status.setText(list.size() + " item(s)");
        } catch (IOException e) { info("Cannot open folder: " + e.getMessage()); }
    }

    private void refresh() { open(current); }
    private void up() {
        if (current.equals(VAULT)) open(HOME);
        else if (current.getParent() != null) open(current.getParent());
    }

    private List<Path> selected() {
        List<Path> list = new ArrayList<>();
        for (int r : table.getSelectedRows()) list.add(shown.get(table.convertRowIndexToModel(r)));
        return list;
    }

    private Path one() {
        List<Path> s = selected();
        if (s.size() == 1) return s.get(0);
        info("Select exactly one item.");
        return null;
    }

    private List<Path> many() {
        List<Path> s = selected();
        if (s.isEmpty()) info("Select at least one item.");
        return s;
    }

    // ---------- CRUD ----------
    private Path askName(String title, String initial, Path dir) {
        String n = (String) JOptionPane.showInputDialog(this, title, "Name", JOptionPane.PLAIN_MESSAGE, null, null, initial);
        if (n == null) return null;
        n = n.trim();
        if (n.isEmpty() || n.equals(".") || n.equals("..") || n.contains("/") || n.contains("\\") || n.startsWith(".pfm-")) {
            info("That name is not allowed.");
            return null;
        }
        return dir.resolve(n);
    }

    private void create(boolean folder) {
        Path p = askName(folder ? "New folder name:" : "New file name:", folder ? "New Folder" : "note.txt", current);
        if (p == null) return;
        try {
            if (folder) Files.createDirectory(p);
            else Files.createFile(p);
            refresh();
        } catch (Exception e) { info("Could not create (does it already exist?): " + e.getMessage()); }
    }

    private void edit() {
        Path p = one();
        if (p == null) return;
        if (Files.isDirectory(p)) { open(p); return; }
        String text;
        try {
            if (Files.size(p) > 2_000_000) throw new IOException("large file");
            text = Files.readString(p);
            if (text.indexOf('\0') >= 0) throw new IOException("binary file");
        } catch (IOException e) {
            try { Desktop.getDesktop().open(p.toFile()); }
            catch (Exception ex) { info("Cannot open this file."); }
            return;
        }
        JTextArea area = new JTextArea(text, 22, 65);
        area.setBackground(BEIGE);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        String[] options = {"Save", "Close"};
        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(area), p.getFileName().toString(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice == 0 || (!area.getText().equals(text) && confirm("Save your changes?"))) {
            try { Files.writeString(p, area.getText()); refresh(); }
            catch (IOException e) { info("Save failed: " + e.getMessage()); }
        }
    }

    private void rename() {
        Path p = one();
        if (p == null) return;
        Path to = askName("New name:", p.getFileName().toString(), p.getParent());
        if (to == null || to.equals(p)) return;
        try { Files.move(p, to); refresh(); }
        catch (IOException e) { info("Rename failed (name may be taken): " + e.getMessage()); }
    }

    private void delete() {
        List<Path> items = many();
        if (items.isEmpty() || !confirm("Permanently delete " + items.size() + " item(s)?")) return;
        run("Deleting", () -> { for (Path p : items) deleteTree(p); });
    }

    private void copy(boolean isCut) {
        List<Path> s = many();
        if (s.isEmpty()) return;
        clipboard = s;
        cut = isCut;
        status.setText((cut ? "Cut " : "Copied ") + s.size() + " item(s). Open a folder and press Paste.");
    }

    private void paste() {
        if (clipboard.isEmpty()) { info("Nothing to paste."); return; }
        Path dest = current;
        List<Path> items = new ArrayList<>(clipboard);
        boolean move = cut;
        if (move) clipboard.clear();
        run(move ? "Moving" : "Copying", () -> {
            for (Path p : items) if (!move || !dest.equals(p.getParent())) transfer(p, dest, move);
        });
    }

    private void search() {
        String q = JOptionPane.showInputDialog(this, "Search this folder and its subfolders for:");
        if (q == null || q.trim().isEmpty()) return;
        Path start = current;
        String query = q.trim().toLowerCase();
        List<Path> found = new ArrayList<>();
        run("Searching", () -> Files.walkFileTree(start, new SimpleFileVisitor<Path>() {
            void check(Path p) { if (!p.equals(start) && p.getFileName() != null && p.getFileName().toString().toLowerCase().contains(query)) found.add(p); }
            public FileVisitResult preVisitDirectory(Path d, BasicFileAttributes a) {
                if (d.equals(VAULT) && !start.equals(VAULT)) return FileVisitResult.SKIP_SUBTREE;
                check(d);
                return FileVisitResult.CONTINUE;
            }
            public FileVisitResult visitFile(Path f, BasicFileAttributes a) { check(f); return FileVisitResult.CONTINUE; }
            public FileVisitResult visitFileFailed(Path f, IOException e) { return FileVisitResult.CONTINUE; }
        }), () -> {
            shown = found;
            searching = true;
            model.fireTableDataChanged();
            status.setText(found.size() + " match(es). Press Refresh to go back.");
        });
    }

    private void properties() {
        Path p = one();
        if (p == null) return;
        long[] total = {0};
        run("Calculating size", () -> {
            try (Stream<Path> s = Files.walk(p)) { total[0] = s.filter(Files::isRegularFile).mapToLong(x -> x.toFile().length()).sum(); }
            return null;
        }, () -> info("Name: " + p.getFileName() + "\nPath: " + p + "\nSize: " + size(total[0])));
    }

    // ---------- ZIP ----------
    private void zip() {
        List<Path> items = many();
        if (items.isEmpty()) return;
        Path named = askName("Zip file name:", "archive.zip", current);
        if (named == null) return;
        Path out = free(named.toString().toLowerCase().endsWith(".zip") ? named : Paths.get(named + ".zip"));
        run("Compressing", () -> {
            try (ZipOutputStream z = new ZipOutputStream(Files.newOutputStream(out))) {
                for (Path item : items) {
                    try (Stream<Path> s = Files.walk(item)) {
                        for (Path p : (Iterable<Path>) s::iterator) {
                            if (p.equals(out)) continue;
                            boolean dir = Files.isDirectory(p);
                            String entry = item.getParent().relativize(p).toString().replace('\\', '/');
                            z.putNextEntry(new ZipEntry(dir ? entry + "/" : entry));
                            if (!dir) Files.copy(p, z);
                            z.closeEntry();
                        }
                    }
                }
            }
        });
    }

    private void unzip() {
        Path p = one();
        if (p == null) return;
        String n = p.getFileName().toString();
        if (!n.toLowerCase().endsWith(".zip")) { info("Select a .zip file."); return; }
        Path dest = free(current.resolve(n.substring(0, n.length() - 4)));
        run("Extracting", () -> {
            try (ZipFile z = new ZipFile(p.toFile())) {
                Files.createDirectory(dest);
                for (ZipEntry e : Collections.list(z.entries())) {
                    Path target = dest.resolve(e.getName()).normalize();
                    if (!target.startsWith(dest)) throw new IOException("Unsafe path in zip: " + e.getName());
                    if (e.isDirectory()) Files.createDirectories(target);
                    else {
                        Files.createDirectories(target.getParent());
                        try (InputStream in = z.getInputStream(e)) { Files.copy(in, target); }
                    }
                }
            }
        });
    }

    // ---------- Encryption (AES-256-GCM) ----------
    static byte[] derive(char[] pass, byte[] salt) throws GeneralSecurityException {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(pass, salt, 200_000, 256)).getEncoded();
    }

    static byte[] random(int n) {
        byte[] b = new byte[n];
        new SecureRandom().nextBytes(b);
        return b;
    }

    static Cipher cipher(int mode, char[] pass, byte[] salt, byte[] iv) throws GeneralSecurityException {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(mode, new SecretKeySpec(derive(pass, salt), "AES"), new GCMParameterSpec(128, iv));
        return c;
    }

    private char[] askPassword(String title, boolean twice) {
        JPasswordField a = new JPasswordField(), b = new JPasswordField();
        Object[] form = twice ? new Object[]{"Password (6+ characters)", a, "Type it again", b} : new Object[]{"Password", a};
        if (JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        if (twice && (a.getPassword().length < 6 || !Arrays.equals(a.getPassword(), b.getPassword()))) {
            info("Passwords must match and have at least 6 characters.");
            return null;
        }
        return a.getPassword();
    }

    private boolean fileForCrypto(Path p) {
        if (Files.isRegularFile(p) && p.toFile().length() <= 200_000_000) return true;
        info("Choose a file under 200 MB. Compress folders to ZIP first.");
        return false;
    }

    private void encrypt() {
        Path p = one();
        if (p == null || !fileForCrypto(p)) return;
        char[] pass = askPassword("Encrypt (a forgotten password cannot be recovered)", true);
        if (pass == null) return;
        boolean remove = confirm("Delete the original after encrypting?");
        Path out = free(p.resolveSibling(p.getFileName() + ".enc"));
        run("Encrypting", () -> {
            byte[] salt = random(16), iv = random(12);
            byte[] data = cipher(Cipher.ENCRYPT_MODE, pass, salt, iv).doFinal(Files.readAllBytes(p));
            try (OutputStream o = Files.newOutputStream(out)) {
                o.write(MAGIC); o.write(salt); o.write(iv); o.write(data);
            }
            if (remove) Files.delete(p);
        });
    }

    private void decrypt() {
        Path p = one();
        if (p == null || !fileForCrypto(p)) return;
        char[] pass = askPassword("Decrypt", false);
        if (pass == null) return;
        String n = p.getFileName().toString();
        Path out = free(p.resolveSibling(n.endsWith(".enc") ? n.substring(0, n.length() - 4) : n + ".dec"));
        run("Decrypting", () -> {
            byte[] all = Files.readAllBytes(p);
            if (all.length < 48 || !Arrays.equals(Arrays.copyOf(all, 4), MAGIC)) throw new IOException("Not a PinkFileManager encrypted file.");
            Cipher c = cipher(Cipher.DECRYPT_MODE, pass, Arrays.copyOfRange(all, 4, 20), Arrays.copyOfRange(all, 20, 32));
            try { Files.write(out, c.doFinal(all, 32, all.length - 32)); }
            catch (AEADBadTagException e) { throw new IOException("Wrong password or damaged file."); }
        });
    }

    // ---------- Secret vault ----------
    private boolean unlock() {
        if (unlocked) return true;
        try {
            Path key = VAULT.resolve(".pfm-key");
            boolean first = !Files.exists(key);
            char[] pass = askPassword(first ? "Create a vault password" : "Unlock vault", first);
            if (pass == null) return false;
            if (first) {
                Files.createDirectories(VAULT);
                try { Files.setAttribute(VAULT, "dos:hidden", true); } catch (Exception ignored) {}
                byte[] salt = random(16);
                Base64.Encoder b = Base64.getEncoder();
                Files.writeString(key, b.encodeToString(salt) + "\n" + b.encodeToString(derive(pass, salt)));
            } else {
                List<String> l = Files.readAllLines(key);
                Base64.Decoder b = Base64.getDecoder();
                if (!MessageDigest.isEqual(derive(pass, b.decode(l.get(0))), b.decode(l.get(1)))) { info("Wrong vault password."); return false; }
            }
            return unlocked = true;
        } catch (Exception e) { info("Vault error: " + e.getMessage()); return false; }
    }

    private Properties index() throws IOException {
        Properties p = new Properties();
        Path f = VAULT.resolve(".pfm-index");
        if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { p.load(r); }
        return p;
    }

    private void saveIndex(Properties p) throws IOException {
        try (Writer w = Files.newBufferedWriter(VAULT.resolve(".pfm-index"))) { p.store(w, "original locations"); }
    }

    private void openVault() { if (unlock()) open(VAULT); }

    private void hideItems() {
        List<Path> items = many();
        if (items.isEmpty()) return;
        if (current.equals(VAULT) || items.stream().anyMatch(VAULT::startsWith)) { info("These items cannot be hidden."); return; }
        if (!unlock()) return;
        run("Hiding", () -> {
            Properties idx = index();
            for (Path p : items) {
                Path moved = transfer(p, VAULT, true);
                idx.setProperty(moved.getFileName().toString(), p.toString());
                saveIndex(idx);
            }
        });
    }

    private void unhide() {
        if (!current.equals(VAULT) || searching) { info("Press Open Vault first, then select items."); return; }
        List<Path> items = many();
        if (items.isEmpty()) return;
        run("Restoring", () -> {
            Properties idx = index();
            for (Path p : items) {
                String name = p.getFileName().toString();
                Path original = Paths.get(idx.getProperty(name, HOME.resolve(name).toString()));
                Files.createDirectories(original.getParent());
                move(p, free(original));
                idx.remove(name);
                saveIndex(idx);
            }
        });
    }

    // ---------- Helpers ----------
    static Path free(Path p) {
        String n = p.getFileName().toString();
        int dot = n.lastIndexOf('.');
        String base = dot > 0 && !Files.isDirectory(p) ? n.substring(0, dot) : n, ext = n.substring(base.length());
        for (int i = 1; Files.exists(p, LinkOption.NOFOLLOW_LINKS); i++) p = p.resolveSibling(base + " (" + i + ")" + ext);
        return p;
    }

    static Path transfer(Path src, Path dir, boolean move) throws IOException {
        if (Files.isDirectory(src) && dir.startsWith(src)) throw new IOException("A folder cannot go inside itself.");
        Path to = free(dir.resolve(src.getFileName()));
        if (move) move(src, to);
        else copyTree(src, to);
        return to;
    }

    static void move(Path src, Path to) throws IOException {
        try { Files.move(src, to); }
        catch (IOException e) { // e.g. a folder moved to another drive
            copyTree(src, to);
            deleteTree(src);
        }
    }

    static void copyTree(Path src, Path to) throws IOException {
        try (Stream<Path> s = Files.walk(src)) {
            for (Path p : (Iterable<Path>) s::iterator) Files.copy(p, to.resolve(src.relativize(p)), LinkOption.NOFOLLOW_LINKS);
        }
    }

    static void deleteTree(Path path) throws IOException {
        try (Stream<Path> s = Files.walk(path)) {
            for (Path p : s.sorted(Comparator.reverseOrder()).collect(Collectors.toList())) Files.delete(p);
        }
    }

    interface Task { void run() throws Exception; }
    interface IOTask { Object run() throws Exception; }

    private void run(String what, Task task) { run(what, () -> { task.run(); return null; }, this::refresh); }

    private void run(String what, IOTask task, Runnable after) {
        busy = true;
        status.setText(what + "...");
        progress.setIndeterminate(true);
        progress.setVisible(true);
        new SwingWorker<Object, Void>() {
            protected Object doInBackground() throws Exception { return task.run(); }
            protected void done() {
                busy = false;
                progress.setVisible(false);
                try {
                    get();
                    status.setText(what + " done.");
                    after.run();
                } catch (InterruptedException | ExecutionException e) {
                    refresh();
                    info(what + " failed: " + e.getCause());
                }
            }
        }.execute();
    }

    static String size(long v) {
        if (v < 1024) return v + " B";
        if (v < 1 << 20) return String.format("%.1f KB", v / 1024.0);
        if (v < 1 << 30) return String.format("%.1f MB", v / 1048576.0);
        return String.format("%.1f GB", v / 1073741824.0);
    }

    private void info(String message) { JOptionPane.showMessageDialog(this, message); }
    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
