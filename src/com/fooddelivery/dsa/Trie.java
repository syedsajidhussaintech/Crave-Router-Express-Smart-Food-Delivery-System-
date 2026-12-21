package com.fooddelivery.dsa;

/**
 * Manually implemented Prefix Tree (Trie) for ultra-fast autocomplete search
 * across restaurant names, cuisines, and food items.
 */
public class Trie<T> {
    private static class TrieNode<T> {
        // Store child transitions in a CustomArrayList of (char, TrieNode) pairs to support full Unicode/punctuation cleanly
        final char ch;
        final CustomArrayList<TrieNode<T>> children = new CustomArrayList<>(4);
        final CustomArrayList<T> payloads = new CustomArrayList<>(2);
        boolean isWord;

        TrieNode(char ch) {
            this.ch = ch;
        }

        TrieNode<T> getChild(char c) {
            for (int i = 0; i < children.size(); i++) {
                TrieNode<T> child = children.get(i);
                if (child.ch == c) {
                    return child;
                }
            }
            return null;
        }

        TrieNode<T> getOrCreateChild(char c) {
            TrieNode<T> existing = getChild(c);
            if (existing != null) {
                return existing;
            }
            TrieNode<T> created = new TrieNode<>(c);
            children.add(created);
            return created;
        }
    }

    private final TrieNode<T> root = new TrieNode<>('\0');
    private int indexedEntryCount = 0;

    public void insert(String key, T payload) {
        if (key == null) {
            return;
        }
        String normalized = key.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return;
        }
        TrieNode<T> curr = root;
        for (int i = 0; i < normalized.length(); i++) {
            curr = curr.getOrCreateChild(normalized.charAt(i));
        }
        if (!curr.isWord) {
            curr.isWord = true;
            indexedEntryCount++;
        }
        if (payload != null && !curr.payloads.contains(payload)) {
            curr.payloads.add(payload);
        }
    }

    public void clear() {
        root.children.clear();
        root.payloads.clear();
        indexedEntryCount = 0;
    }

    /**
     * Returns all payloads matching the given prefix (up to limit).
     */
    public CustomArrayList<T> searchPrefix(String prefix, int limit) {
        CustomArrayList<T> results = new CustomArrayList<>();
        if (prefix == null) {
            return results;
        }
        String normalized = prefix.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return results;
        }
        TrieNode<T> curr = root;
        for (int i = 0; i < normalized.length(); i++) {
            curr = curr.getChild(normalized.charAt(i));
            if (curr == null) {
                return results;
            }
        }
        collectPayloads(curr, results, limit);
        return results;
    }

    /**
     * Returns matched keys for autocomplete display.
     */
    public CustomArrayList<String> autocompleteKeys(String prefix, int limit) {
        CustomArrayList<String> keys = new CustomArrayList<>();
        if (prefix == null) {
            return keys;
        }
        String normalized = prefix.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return keys;
        }
        TrieNode<T> curr = root;
        for (int i = 0; i < normalized.length(); i++) {
            curr = curr.getChild(normalized.charAt(i));
            if (curr == null) {
                return keys;
            }
        }
        collectKeys(curr, new StringBuilder(normalized), keys, limit);
        return keys;
    }

    public int getIndexedEntryCount() {
        return indexedEntryCount;
    }

    private void collectPayloads(TrieNode<T> node, CustomArrayList<T> results, int limit) {
        if (results.size() >= limit) {
            return;
        }
        if (node.isWord) {
            for (int i = 0; i < node.payloads.size(); i++) {
                T p = node.payloads.get(i);
                if (!results.contains(p)) {
                    results.add(p);
                    if (results.size() >= limit) {
                        return;
                    }
                }
            }
        }
        for (int i = 0; i < node.children.size(); i++) {
            collectPayloads(node.children.get(i), results, limit);
            if (results.size() >= limit) {
                return;
            }
        }
    }

    private void collectKeys(TrieNode<T> node, StringBuilder path, CustomArrayList<String> keys, int limit) {
        if (keys.size() >= limit) {
            return;
        }
        if (node.isWord) {
            keys.add(path.toString());
            if (keys.size() >= limit) {
                return;
            }
        }
        for (int i = 0; i < node.children.size(); i++) {
            TrieNode<T> child = node.children.get(i);
            path.append(child.ch);
            collectKeys(child, path, keys, limit);
            path.deleteCharAt(path.length() - 1);
            if (keys.size() >= limit) {
                return;
            }
        }
    }
}
