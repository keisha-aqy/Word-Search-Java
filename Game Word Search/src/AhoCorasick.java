import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    TrieNode failureLink = null;
    List<String> outputs = new ArrayList<>();
    boolean isEndOfWord = false;
}

public class AhoCorasick {
    private TrieNode root;

    public AhoCorasick() {
        root = new TrieNode();
    }

    public void addPattern(String pattern) {
        TrieNode node = root;
        for (char c : pattern.toCharArray()) {
            node = node.children.computeIfAbsent(c, k -> new TrieNode());
        }
        node.isEndOfWord = true;
        node.outputs.add(pattern);
    }

    public void buildFailureLinks() {
        Queue<TrieNode> queue = new LinkedList<>();

        // Inisialisasi failure link untuk depth 1
        for (TrieNode child : root.children.values()) {
            child.failureLink = root;
            queue.add(child);
        }

        // BFS untuk membangun failure link
        while (!queue.isEmpty()) {
            TrieNode current = queue.poll();

            for (Map.Entry<Character, TrieNode> entry : current.children.entrySet()) {
                char c = entry.getKey();
                TrieNode child = entry.getValue();

                queue.add(child);

                TrieNode failure = current.failureLink;
                while (failure != null && !failure.children.containsKey(c)) {
                    failure = failure.failureLink;
                }

                if (failure == null) {
                    child.failureLink = root;
                } else {
                    child.failureLink = failure.children.get(c);
                }

                // Gabungkan outputs
                child.outputs.addAll(child.failureLink.outputs);
            }
        }
    }

    public List<MatchResult> search(String text) {
        List<MatchResult> results = new ArrayList<>();
        TrieNode current = root;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            while (current != null && !current.children.containsKey(c)) {
                current = current.failureLink;
            }

            if (current == null) {
                current = root;
                continue;
            }

            current = current.children.get(c);

            for (String pattern : current.outputs) {
                results.add(new MatchResult(pattern, i - pattern.length() + 1, i));
            }
        }

        return results;
    }

    class MatchResult {
        String pattern;
        int start;
        int end;

        MatchResult(String pattern, int start, int end) {
            this.pattern = pattern;
            this.start = start;
            this.end = end;
        }
    }
}