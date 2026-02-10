import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class WordSearchFrame extends JFrame {
    private WordSearchBoard board;
    private JTextField searchField;
    private JTextArea resultArea;
    private JLabel timeBacktrackingLabel;
    private JLabel timeAhoCorasickLabel;
    private JComboBox<String> algorithmComboBox;
    private Set<String> fruitWords;

    public WordSearchFrame() {
        setTitle("Word Search Puzzle - Perbandingan Algoritma");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Inisialisasi kata buah
        initializeFruitWords();

        // Panel kiri untuk input
        JPanel leftPanel = createLeftPanel();

        // Panel tengah untuk papan
        board = new WordSearchBoard();
        JScrollPane boardScroll = new JScrollPane(board);
        boardScroll.setBorder(BorderFactory.createTitledBorder("Papan Word Search (10x10)"));

        // Panel kanan untuk hasil
        JPanel rightPanel = createRightPanel();

        // Tambahkan komponen ke frame
        add(leftPanel, BorderLayout.WEST);
        add(boardScroll, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        pack();
        setSize(1200, 700);
        setLocationRelativeTo(null);
    }

    private void initializeFruitWords() {
        fruitWords = new HashSet<>(Arrays.asList(
                "APEL", "PISANG", "JERUK", "MANGGA", "ANGGUR",
                "SEMANGKA", "MELON", "STRAWBERRY", "BLUEBERRY",
                "RAMBUTAN", "DURIAN", "SALAK", "NANAS", "PEPAYA",
                "KIWI", "LEMON", "LIMAU", "ALPUKAT", "MANGIS",
                "MARKISA", "JAMBU", "SIRSAK", "NANGKA", "BUAHNAGA"
        ));
    }

    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(300, 0));

        // Judul
        JLabel titleLabel = new JLabel("Word Search Puzzle");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Input kata
        JLabel inputLabel = new JLabel("Masukkan kata yang dicari:");
        inputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchField = new JTextField();
        searchField.setMaximumSize(new Dimension(280, 30));

        // Pilihan algoritma
        JLabel algoLabel = new JLabel("Pilih algoritma:");
        algoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] algorithms = {"Kedua Algoritma", "Backtracking", "Aho-Corasick"};
        algorithmComboBox = new JComboBox<>(algorithms);
        algorithmComboBox.setMaximumSize(new Dimension(280, 30));

        // Tombol pencarian
        JButton searchButton = new JButton("Cari Kata");
        searchButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        searchButton.setPreferredSize(new Dimension(150, 40));
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));

        // Tombol reset
        JButton resetButton = new JButton("Reset Papan");
        resetButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetButton.setPreferredSize(new Dimension(150, 40));

        // Spacer
        Component verticalStrut = Box.createVerticalStrut(20);

        // Informasi buah
        JLabel infoLabel = new JLabel("<html><b>Daftar Buah yang Valid:</b><br>" +
                "Apel, Pisang, Jeruk, Mangga, Anggur,<br>" +
                "Semangka, Melon, Strawberry, Blueberry,<br>" +
                "Rambutan, Durian, Salak, Nanas, Pepaya,<br>" +
                "Kiwi, Lemon, Limau, Alpukat</html>");
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // Tambahkan action listener
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });

        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                board.resetBoard();
                resultArea.setText("");
                timeBacktrackingLabel.setText("Backtracking: - ms");
                timeAhoCorasickLabel.setText("Aho-Corasick: - ms");
                searchField.setText("");
            }
        });

        // Tambahkan komponen ke panel
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(inputLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(searchField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(algoLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(algorithmComboBox);
        panel.add(Box.createVerticalStrut(20));
        panel.add(searchButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(resetButton);
        panel.add(Box.createVerticalStrut(20));
        panel.add(infoLabel);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(350, 0));

        // Panel hasil
        JLabel resultTitle = new JLabel("Hasil Pencarian");
        resultTitle.setFont(new Font("Arial", Font.BOLD, 16));
        resultTitle.setHorizontalAlignment(SwingConstants.CENTER);

        resultArea = new JTextArea(10, 30);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane resultScroll = new JScrollPane(resultArea);

        // Panel waktu eksekusi
        JPanel timePanel = new JPanel();
        timePanel.setLayout(new BoxLayout(timePanel, BoxLayout.Y_AXIS));
        timePanel.setBorder(BorderFactory.createTitledBorder("Waktu Eksekusi"));

        timeBacktrackingLabel = new JLabel("Backtracking: - ms");
        timeAhoCorasickLabel = new JLabel("Aho-Corasick: - ms");

        timeBacktrackingLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        timeAhoCorasickLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        timePanel.add(timeBacktrackingLabel);
        timePanel.add(Box.createVerticalStrut(10));
        timePanel.add(timeAhoCorasickLabel);

        timeBacktrackingLabel.setForeground(Color.BLUE);
        timeAhoCorasickLabel.setForeground(Color.BLUE);

        // Panel perbandingan
        JPanel comparisonPanel = new JPanel();
        comparisonPanel.setBorder(BorderFactory.createTitledBorder("Perbandingan Algoritma"));
        comparisonPanel.setLayout(new BoxLayout(comparisonPanel, BoxLayout.Y_AXIS));

        JLabel algo1Label = new JLabel("Backtracking:");
        JLabel algo1Desc = new JLabel("<html>• DFS dengan backtracking<br>• Cocok untuk pencarian tunggal<br>• Kompleksitas: O(N×M×8^L)</html>");

        JLabel algo2Label = new JLabel("Aho-Corasick:");
        JLabel algo2Desc = new JLabel("<html>• Finite state automaton<br>• Cocok untuk multi-pattern<br>• Kompleksitas: O(N+M+Z)</html>");

        algo1Label.setFont(new Font("Arial", Font.BOLD, 14));
        algo2Label.setFont(new Font("Arial", Font.BOLD, 14));

        comparisonPanel.add(algo1Label);
        comparisonPanel.add(algo1Desc);
        comparisonPanel.add(Box.createVerticalStrut(15));
        comparisonPanel.add(algo2Label);
        comparisonPanel.add(algo2Desc);

        // Tambahkan semua ke panel kanan
        panel.add(resultTitle, BorderLayout.NORTH);
        panel.add(resultScroll, BorderLayout.CENTER);
        panel.add(timePanel, BorderLayout.SOUTH);

        // Panel tambahan untuk perbandingan
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.add(timePanel);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(comparisonPanel);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void performSearch() {
        String word = searchField.getText().trim().toUpperCase();

        if (word.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan kata terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (word.length() < 2) {
            JOptionPane.showMessageDialog(this, "Kata terlalu pendek!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();

        // Reset highlight & hasil sebelum searching
        board.clearHighlights();

        boolean foundBacktracking = false;
        boolean foundAho = false;
        long backtrackingTime = 0;
        long ahoCorasickTime = 0;

        // Reset waktu label & warna
        timeBacktrackingLabel.setText("Backtracking: - ms");
        timeAhoCorasickLabel.setText("Aho-Corasick: - ms");
        timeBacktrackingLabel.setForeground(Color.BLACK);
        timeAhoCorasickLabel.setForeground(Color.BLACK);

        // BACKTRACKING
        if (selectedAlgorithm.equals("Backtracking") || selectedAlgorithm.equals("Kedua Algoritma")) {
            long startTime = System.nanoTime();
            foundBacktracking = board.searchWithBacktracking(word);
            long endTime = System.nanoTime();
            backtrackingTime = (endTime - startTime) / 1_000_000; // ms
        }

        // AHO-CORASICK
        if (selectedAlgorithm.equals("Aho-Corasick") || selectedAlgorithm.equals("Kedua Algoritma")) {
            long startTime = System.nanoTime();
            foundAho = board.searchWithAhoCorasick(word);
            long endTime = System.nanoTime();
            ahoCorasickTime = (endTime - startTime) / 1_000_000; // ms
        }

        // combine results depending selection
        boolean found;
        if (selectedAlgorithm.equals("Backtracking")) {
            found = foundBacktracking;
        } else if (selectedAlgorithm.equals("Aho-Corasick")) {
            found = foundAho;
        } else {
            found = foundBacktracking || foundAho;
        }

        // Jika kata valid sebagai buah tetapi belum ditemukan oleh algoritma,
        // jalankan brute-force fallback untuk memastikan highlight jika memang ada.
        boolean isValidFruit = fruitWords.contains(word);
        if (isValidFruit && !found) {
            boolean fallbackFound = board.bruteForceSearch(word);
            if (fallbackFound) {
                found = true;
                System.out.println("Fallback bruteForceSearch berhasil menemukan kata: " + word);
            } else {
                System.out.println("Fallback gagal menemukan kata: " + word);
            }
        }

        // Debug: print posisi yang ditemukan ke console
        java.util.List<Point> fp = board.getFoundPositions();
        if (!fp.isEmpty()) {
            System.out.println("Found positions for '" + word + "':");
            for (Point p : fp) {
                System.out.println("  (" + p.x + "," + p.y + ") -> char=" + boardCharAt(p.x, p.y));
            }
        } else {
            System.out.println("No positions found for '" + word + "'.");
        }

        // Update hasil teks
        String result = generateResult(word, found);
        resultArea.setText(result);

        // Update waktu sesuai pilihan
        if (selectedAlgorithm.equals("Kedua Algoritma")) {
            timeBacktrackingLabel.setText(String.format("Backtracking: %,d ms", backtrackingTime));
            timeAhoCorasickLabel.setText(String.format("Aho-Corasick: %,d ms", ahoCorasickTime));

            if (backtrackingTime > 0 && ahoCorasickTime > 0) {
                if (backtrackingTime < ahoCorasickTime) {
                    timeBacktrackingLabel.setText(timeBacktrackingLabel.getText() + " ✓ LEBIH CEPAT");
                    timeBacktrackingLabel.setForeground(Color.GREEN);
                    timeAhoCorasickLabel.setForeground(Color.BLACK);
                } else if (ahoCorasickTime < backtrackingTime) {
                    timeAhoCorasickLabel.setText(timeAhoCorasickLabel.getText() + " ✓ LEBIH CEPAT");
                    timeAhoCorasickLabel.setForeground(Color.GREEN);
                    timeBacktrackingLabel.setForeground(Color.BLACK);
                }
            }
        } else if (selectedAlgorithm.equals("Backtracking")) {
            timeBacktrackingLabel.setText(String.format("Backtracking: %,d ms", backtrackingTime));
            timeAhoCorasickLabel.setText("Aho-Corasick: - ms");
        } else {
            timeBacktrackingLabel.setText("Backtracking: - ms");
            timeAhoCorasickLabel.setText(String.format("Aho-Corasick: %,d ms", ahoCorasickTime));
        }

        // Force repaint (agar highlight muncul)
        board.repaint();
    }
    private char boardCharAt(int r, int c) {
        // Coba akses via public method jika ada (jika tidak, kita akan print '?')
        try {
            java.lang.reflect.Field f = board.getClass().getDeclaredField("board");
            f.setAccessible(true);
            char[][] b = (char[][]) f.get(board);
            return b[r][c];
        } catch (Exception ex) {
            return '?';
        }
    }

    private String generateResult(String word, boolean foundInBoard) {
        StringBuilder result = new StringBuilder();

        if (foundInBoard) {
            if (fruitWords.contains(word)) {
                result.append("✅ BUAH \"").append(word).append("\" DITEMUKAN\n\n");
                result.append("Status: Kata valid (termasuk nama buah)\n");
                result.append("Posisi: Lihat highlight pada papan\n");
            } else {
                result.append("⚠️ KATA \"").append(word).append("\" ADA DALAM PAPAN\n");
                result.append("   NAMUN BUKAN NAMA BUAH\n\n");
                result.append("Status: Kata ditemukan tapi bukan buah\n");
                result.append("Catatan: Input harus nama buah yang valid\n");
            }
        }

        result.append("\n--- INFORMASI ---\n");
        result.append("Kata dicari: ").append(word).append("\n");
        result.append("Panjang kata: ").append(word.length()).append("\n");
        result.append("Valid sebagai buah: ").append(fruitWords.contains(word) ? "Ya" : "Tidak").append("\n");
        result.append("\nAlgoritma yang digunakan: ").append(algorithmComboBox.getSelectedItem()).append("\n");

        return result.toString();
    }
}

