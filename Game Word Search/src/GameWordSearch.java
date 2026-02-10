import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GameWordSearch {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WordSearchFrame frame = new WordSearchFrame();
            frame.setVisible(true);
        });
    }
}