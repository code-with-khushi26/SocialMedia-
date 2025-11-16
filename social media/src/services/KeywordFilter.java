package services;

import filehandler.FileHandler;
import java.util.*;

public class KeywordFilter {
    private Set<String> bannedWords;
    private FileHandler fileHandler;
    private static final String BANNED_WORDS_FILE = "data/bannedwords.txt";
    
    public KeywordFilter(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.bannedWords = new HashSet<>();
        loadBannedWords();
    }

    private void loadBannedWords() {
        try {
            List<String> lines = fileHandler.readFile(BANNED_WORDS_FILE);
            bannedWords.clear();
            
            for (String line : lines) {
                if (line != null && !line.trim().isEmpty()) {
                    bannedWords.add(line.trim().toLowerCase());
                }
            }
            
            System.out.println("Loaded " + bannedWords.size() + " banned words.");
        } catch (Exception e) {
            System.out.println("No banned words file found. Starting with empty list.");
            bannedWords = new HashSet<>();
        }
    }

    public boolean containsBannedWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        
        String lowerText = text.toLowerCase();
        
        for (String bannedWord : bannedWords) {
            if (lowerText.contains(bannedWord)) {
                return true;
            }
        }
        
        return false;
    }

    public boolean addBannedWord(String word) {
        if (word == null || word.trim().isEmpty()) {
            System.out.println("Error: Banned word cannot be empty.");
            return false;
        }
        
        String normalizedWord = word.trim().toLowerCase();
        
        if (bannedWords.contains(normalizedWord)) {
            System.out.println("Word already in banned list.");
            return false;
        }
        
        bannedWords.add(normalizedWord);
        saveBannedWords();
        System.out.println("Banned word added: " + normalizedWord);
        return true;
    }

    public boolean removeBannedWord(String word) {
        if (word == null || word.trim().isEmpty()) {
            return false;
        }
        
        String normalizedWord = word.trim().toLowerCase();
        
        if (bannedWords.remove(normalizedWord)) {
            saveBannedWords();
            System.out.println("Banned word removed: " + normalizedWord);
            return true;
        }
        
        System.out.println("Word not found in banned list.");
        return false;
    }

    public Set<String> getBannedWords() {
        return new HashSet<>(bannedWords);
    }

    public boolean isBanned(String word) {
        if (word == null) return false;
        return bannedWords.contains(word.trim().toLowerCase());
    }

    public String filterText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }
        
        String filteredText = text;
        
        for (String bannedWord : bannedWords) {
            String replacement = "*".repeat(bannedWord.length());
            filteredText = filteredText.replaceAll("(?i)" + bannedWord, replacement);
        }
        
        return filteredText;
    }

    public List<String> findBannedWords(String text) {
        List<String> found = new ArrayList<>();
        
        if (text == null || text.trim().isEmpty()) {
            return found;
        }
        
        String lowerText = text.toLowerCase();
        
        for (String bannedWord : bannedWords) {
            if (lowerText.contains(bannedWord)) {
                found.add(bannedWord);
            }
        }
        
        return found;
    }

    private void saveBannedWords() {
        try {
            List<String> lines = new ArrayList<>(bannedWords);
            Collections.sort(lines);
            fileHandler.writeFile(BANNED_WORDS_FILE, lines);
        } catch (Exception e) {
            System.err.println("Error saving banned words: " + e.getMessage());
        }
    }

    public void clearAllBannedWords() {
        bannedWords.clear();
        saveBannedWords();
        System.out.println("All banned words cleared.");
    }
    public void displayBannedWords() {
        if (bannedWords.isEmpty()) {
            System.out.println("No banned words configured.");
            return;
        }
        
        System.out.println("\n===== Banned Words =====");
        List<String> sortedWords = new ArrayList<>(bannedWords);
        Collections.sort(sortedWords);
        
        int count = 1;
        for (String word : sortedWords) {
            System.out.println(count++ + ". " + word);
        }
        System.out.println("========================\n");
    }

    public int getBannedWordsCount() {
        return bannedWords.size();
    }
}