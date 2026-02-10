import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

class Position {
    int startX, startY;
    int endX, endY;

    public Position(int startX, int startY, int endX, int endY) {
        this.startX = startX;
        this.startY = startY;
        this.endX  = endX;
        this.endY  = endY;
    }
}

public class WordSearchBoard extends JPanel {
    private static final int ROWS = 10;
    private static final int COLS = 10;
    private static final int CELL_SIZE = 50;

    private char[][] board;
    private boolean[][] highlighted;
    private Random random;
    private List<String> hiddenWords;
    private List<Point> foundPositions;

    public WordSearchBoard() {
        random = new Random();
        board = new char[ROWS][COLS];
        highlighted = new boolean[ROWS][COLS];
        hiddenWords = new ArrayList<>();
        foundPositions = new ArrayList<>();

        setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        initializeBoard();
        hideFruitWords();
    }

    private void initializeBoard() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                board[i][j] = (char) ('A' + random.nextInt(26));
            }
        }
    }

    private void hideFruitWords() {
        String[] fruits = {"APEL", "PISANG", "JERUK", "MANGGA", "ANGGUR", "MELON", "KIWI", "LEMON"};

        for (String w : fruits) {
            if (random.nextDouble() < 0.7) {
                hideWord(w);
            }
        }
    }

    private void hideWord(String word) {
        int attempts = 0;
        while (attempts < 100) {
            int dir = random.nextInt(8);
            int r = random.nextInt(ROWS);
            int c = random.nextInt(COLS);

            if (canPlaceWord(word, r, c, dir)) {
                placeWord(word, r, c, dir);
                hiddenWords.add(word);
                return;
            }
            attempts++;
        }
    }

    private boolean canPlaceWord(String word, int row, int col, int direction) {
        int dr = 0, dc = 0;

        switch (direction) {
            case 0: dr = 0; dc = 1; break;
            case 1: dr = 0; dc = -1; break;
            case 2: dr = 1; dc = 0; break;
            case 3: dr = -1; dc = 0; break;
            case 4: dr = 1; dc = 1; break;
            case 5: dr = 1; dc = -1; break;
            case 6: dr = -1; dc = 1; break;
            case 7: dr = -1; dc = -1; break;
        }

        for (int i = 0; i < word.length(); i++) {
            int nr = row + dr * i;
            int nc = col + dc * i;

            if (nr < 0 || nr >= ROWS || nc < 0 || nc >= COLS)
                return false;

            if (board[nr][nc] != word.charAt(i))
                return false;
        }
        return true;
    }

    private void placeWord(String word, int row, int col, int direction) {
        int dr = 0, dc = 0;

        switch (direction) {
            case 0: dr = 0; dc = 1; break;
            case 1: dr = 0; dc = -1; break;
            case 2: dr = 1; dc = 0; break;
            case 3: dr = -1; dc = 0; break;
            case 4: dr = 1; dc = 1; break;
            case 5: dr = 1; dc = -1; break;
            case 6: dr = -1; dc = 1; break;
            case 7: dr = -1; dc = -1; break;
        }

        for (int i = 0; i < word.length(); i++) {
            int nr = row + dr * i;
            int nc = col + dc * i;
            board[nr][nc] = word.charAt(i);
        }
    }

    public boolean searchWithBacktracking(String word) {
        clearHighlights();
        foundPositions.clear();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == word.charAt(0)) {
                    List<Point> pos = new ArrayList<>();
                    if (backtrack(word, i, j, 0, pos, -1, -1)) {
                        for (Point p : foundPositions) {
                            highlighted[p.x][p.y] = true;
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean backtrack(String word, int r, int c, int idx,
                              List<Point> pos, int dr, int dc) {

        if (idx == word.length()) {
            foundPositions.addAll(pos);
            return true;
        }

        if (r < 0 || r >= ROWS || c < 0 || c >= COLS ||
                board[r][c] != word.charAt(idx)) {
            return false;
        }

        pos.add(new Point(r, c));

        if (dr == -1 && dc == -1) {
            int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0},{1,1},{1,-1},{-1,1},{-1,-1}};

            for (int[] d : dirs) {
                List<Point> np = new ArrayList<>(pos);
                if (backtrack(word, r + d[0], c + d[1], idx + 1, np, d[0], d[1])) {
                    return true;
                }
            }
        } else {
            if (backtrack(word, r + dr, c + dc, idx + 1, pos, dr, dc)) {
                return true;
            }
        }

        pos.remove(pos.size() - 1);
        return false;
    }

    public boolean searchWithAhoCorasick(String word) {
        clearHighlights();
        foundPositions.clear();
        return kmpSearch(word);
    }

    private boolean kmpSearch(String pattern) {
        int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0},{1,1},{1,-1},{-1,1},{-1,-1}};
        int[] lps = computeLPS(pattern);
        boolean found = false;

        for (int[] d : dirs) {
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (kmpSearchInDirection(pattern, r, c, d[0], d[1], lps))
                        found = true;
                }
            }
        }
        return found;
    }

    private int[] computeLPS(String pat) {
        int[] lps = new int[pat.length()];
        int len = 0, i = 1;

        while (i < pat.length()) {
            if (pat.charAt(i) == pat.charAt(len)) {
                lps[i++] = ++len;
            } else if (len != 0) {
                len = lps[len - 1];
            } else {
                lps[i++] = 0;
            }
        }
        return lps;
    }

    private boolean kmpSearchInDirection(String pat, int r, int c, int dr, int dc, int[] lps) {
        int i = 0;
        List<Point> pos = new ArrayList<>();

        while (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
            if (pat.charAt(i) == board[r][c]) {
                pos.add(new Point(r, c));
                i++;
                if (i == pat.length()) {
                    for (Point p : pos) highlighted[p.x][p.y] = true;
                    return true;
                }
                r += dr;
                c += dc;
            } else {
                if (i != 0) {
                    i = lps[i - 1];
                    pos = pos.subList(0, i);
                } else {
                    r += dr;
                    c += dc;
                }
            }
        }
        return false;
    }

    public void clearHighlights() {
        for (int i = 0; i < ROWS; i++)
            Arrays.fill(highlighted[i], false);
        foundPositions.clear();
        repaint();
    }

    public void resetBoard() {
        initializeBoard();
        hideFruitWords();
        clearHighlights();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {

                if (highlighted[r][c]) {
                    g2.setColor(new Color(255, 255, 200));
                    g2.fillRect(c * CELL_SIZE + 2, r * CELL_SIZE + 2,
                            CELL_SIZE - 4, CELL_SIZE - 4);
                }

                g2.setColor(Color.BLACK);
                g2.drawRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);

                g2.setFont(new Font("Arial", Font.BOLD, 20));
                g2.drawString(String.valueOf(board[r][c]),
                        c * CELL_SIZE + CELL_SIZE / 2 - 6,
                        r * CELL_SIZE + CELL_SIZE / 2 + 8);
            }
        }
    }

    private void highlightFoundWord(Position pos) {
        // Jika horizontal
        if (pos.startY == pos.endY) {
            int row = pos.startY;
            for (int col = pos.startX; col <= pos.endX; col++) {
                highlighted[row][col] = true;
            }
        }

        // Jika vertikal
        else if (pos.startX == pos.endX) {
            int col = pos.startX;
            for (int row = pos.startY; row <= pos.endY; row++) {
                highlighted[row][col] = true;
            }
        }

        // Jika diagonal ↘ (turun kanan)
        else if ((pos.endX - pos.startX) == (pos.endY - pos.startY)) {
            int x = pos.startX;
            int y = pos.startY;

            while (x <= pos.endX && y <= pos.endY) {
                highlighted[y][x] = true;
                x++;
                y++;
            }
        }

        // Jika diagonal ↗ (naik kanan)
        else if ((pos.endX - pos.startX) == -(pos.endY - pos.startY)) {
            int x = pos.startX;
            int y = pos.startY;

            while (x <= pos.endX && y >= pos.endY) {
                highlighted[y][x] = true;
                x++;
                y--;
            }
        }
    }
    // RETURN shallow copy list posisi yang ditemukan (digunakan oleh UI untuk debug)
    public List<Point> getFoundPositions() {
        return new ArrayList<>(foundPositions);
    }

    // Brute-force search sederhana: cocokkan karakter berurutan di semua arah (non-KMP, non-backtracking)
    public boolean bruteForceSearch(String word) {
        clearHighlights();
        int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0},{1,1},{1,-1},{-1,1},{-1,-1}};
        boolean found = false;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                for (int[] d : dirs) {
                    if (searchSimpleInDirection(word, r, c, d[0], d[1])) {
                        found = true;
                        // jangan return langsung; biarkan menandai semua kemungkinan
                    }
                }
            }
        }

        if (found) repaint();
        return found;
    }

    // pencarian sederhana di satu arah (sequential match)
    private boolean searchSimpleInDirection(String word, int startR, int startC, int dr, int dc) {
        int r = startR, c = startC;
        List<Point> pos = new ArrayList<>();

        for (int i = 0; i < word.length(); i++) {
            if (r < 0 || r >= ROWS || c < 0 || c >= COLS) return false;
            if (board[r][c] != word.charAt(i)) return false;
            pos.add(new Point(r, c));
            r += dr;
            c += dc;
        }

        // jika cocok, highlight semua posisi
        for (Point p : pos) highlighted[p.x][p.y] = true;
        foundPositions.addAll(pos);
        return true;
    }

}
