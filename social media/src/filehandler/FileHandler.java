package filehandler;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileHandler {
    private static final String DATA_DIR = "data/";
    

    public FileHandler() {
        initializeDataDirectory();

    }

    private void initializeDataDirectory() {
        try {
            File dataDir = new File(DATA_DIR);
            if (!dataDir.exists()) {
                dataDir.mkdirs();
                System.out.println("Data directory created.");
            }
            

            initializeFile("users.txt");
            initializeFile("posts.txt");
            initializeFile("comments.txt");
            initializeFile("notifications.txt");
            initializeFile("bannedwords.txt");
            
        } catch (Exception e) {
            System.err.println("Error initializing data directory: " + e.getMessage());
        }
    }
    

    private void initializeFile(String filename) {
        try {
            File file = new File(DATA_DIR + filename);
            if (!file.exists()) {
                file.createNewFile();
                System.out.println("Created file: " + filename);
                

                if (filename.equals("bannedwords.txt")) {
                    createDefaultBannedWords();
                }
            }
        } catch (IOException e) {
            System.err.println("Error creating file " + filename + ": " + e.getMessage());
        }
    }
    

    private void createDefaultBannedWords() {
        List<String> defaultWords = Arrays.asList(
            "badword1",
            "badword2",
            "spam",
            "inappropriate"
        );
        writeFile("bannedwords.txt", defaultWords);
    }
    

    public List<String> readFile(String filepath) {
        List<String> lines = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + filepath + ". Creating new file.");
            try {
                new File(filepath).createNewFile();
            } catch (IOException ex) {
                System.err.println("Error creating file: " + ex.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        
        return lines;
    }
    

    public void writeFile(String filepath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
    

    public void appendToFile(String filepath, String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error appending to file: " + e.getMessage());
        }
    }
    

    public void appendToFile(String filepath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath, true))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error appending to file: " + e.getMessage());
        }
    }
    

    public boolean deleteFile(String filepath) {
        try {
            File file = new File(filepath);
            if (file.exists()) {
                return file.delete();
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error deleting file: " + e.getMessage());
            return false;
        }
    }

    public boolean fileExists(String filepath) {
        return new File(filepath).exists();
    }

    public long getFileSize(String filepath) {
        File file = new File(filepath);
        if (file.exists()) {
            return file.length();
        }
        return 0;
    }
    

  public void clearFile(String filepath) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {

        writer.flush();
    } catch (IOException e) {
        System.err.println("Error clearing file: " + e.getMessage());
    }
}
    

    public boolean backupFile(String filepath) {
        try {
            File originalFile = new File(filepath);
            if (!originalFile.exists()) {
                System.out.println("File does not exist: " + filepath);
                return false;
            }
            
            String backupPath = filepath + ".backup";
            Files.copy(originalFile.toPath(), Paths.get(backupPath), 
                      StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("Backup created: " + backupPath);
            return true;
        } catch (IOException e) {
            System.err.println("Error creating backup: " + e.getMessage());
            return false;
        }
    }
    

    public boolean restoreFromBackup(String filepath) {
        try {
            String backupPath = filepath + ".backup";
            File backupFile = new File(backupPath);
            
            if (!backupFile.exists()) {
                System.out.println("Backup file does not exist: " + backupPath);
                return false;
            }
            
            Files.copy(backupFile.toPath(), Paths.get(filepath), 
                      StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("Restored from backup: " + backupPath);
            return true;
        } catch (IOException e) {
            System.err.println("Error restoring from backup: " + e.getMessage());
            return false;
        }
    }
    

    public int countLines(String filepath) {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            while (reader.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            System.err.println("Error counting lines: " + e.getMessage());
        }
        return count;
    }
    

    public List<String> searchInFile(String filepath, String searchText) {
        List<String> results = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.toLowerCase().contains(searchText.toLowerCase())) {
                    results.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error searching file: " + e.getMessage());
        }
        
        return results;
    }

    public boolean replaceLine(String filepath, String oldLine, String newLine) {
        List<String> lines = readFile(filepath);
        boolean found = false;
        
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).equals(oldLine)) {
                lines.set(i, newLine);
                found = true;
                break;
            }
        }
        
        if (found) {
            writeFile(filepath, lines);
            return true;
        }
        
        return false;
    }
    

    public boolean removeLine(String filepath, String lineToRemove) {
        List<String> lines = readFile(filepath);
        boolean removed = lines.remove(lineToRemove);
        
        if (removed) {
            writeFile(filepath, lines);
        }
        
        return removed;
    }
    

    public List<String> getDataFiles() {
        List<String> files = new ArrayList<>();
        File dataDir = new File(DATA_DIR);
        
        if (dataDir.exists() && dataDir.isDirectory()) {
            File[] fileList = dataDir.listFiles();
            if (fileList != null) {
                for (File file : fileList) {
                    if (file.isFile()) {
                        files.add(file.getName());
                    }
                }
            }
        }
        
        return files;
    }
    

    public void displayFileStatistics() {
        System.out.println("\n===== File Statistics =====");
        
        String[] files = {"users.txt", "posts.txt", "comments.txt", 
                         "notifications.txt", "bannedwords.txt"};
        
        for (String filename : files) {
            String filepath = DATA_DIR + filename;
            if (fileExists(filepath)) {
                int lineCount = countLines(filepath);
                long fileSize = getFileSize(filepath);
                System.out.println(filename + ":");
                System.out.println("  Lines: " + lineCount);
                System.out.println("  Size: " + fileSize + " bytes");
            } else {
                System.out.println(filename + ": File not found");
            }
        }
        
        System.out.println("===========================\n");
    }
    

    public void backupAllData() {
        System.out.println("Creating backup of all data files...");
        
        String[] files = {"users.txt", "posts.txt", "comments.txt", 
                         "notifications.txt", "bannedwords.txt"};
        
        int successCount = 0;
        for (String filename : files) {
            if (backupFile(DATA_DIR + filename)) {
                successCount++;
            }
        }
        
        System.out.println("Backup complete: " + successCount + "/" + files.length + " files backed up.");
    }
    

    @SuppressWarnings("unused")
  public void cleanupBackups() {
    File dataDir = new File(DATA_DIR);
    
    if (dataDir.exists() && dataDir.isDirectory()) {
        File[] files = dataDir.listFiles((_dir, name) -> name.endsWith(".backup"));
        
        if (files != null) {
            for (File file : files) {
                if (file.delete()) {
                    System.out.println("Deleted backup: " + file.getName());
                }
            }
        }
    }
}
    

    public boolean validateDataIntegrity() {
        System.out.println("Validating data integrity...");
        
        boolean allValid = true;
        String[] files = {"users.txt", "posts.txt", "comments.txt", "notifications.txt"};
        
        for (String filename : files) {
            String filepath = DATA_DIR + filename;
            try {
                List<String> lines = readFile(filepath);
                System.out.println(filename + ": OK (" + lines.size() + " entries)");
            } catch (Exception e) {
                System.err.println(filename + ": CORRUPTED - " + e.getMessage());
                allValid = false;
            }
        }
        
        if (allValid) {
            System.out.println("All data files are valid.");
        } else {
            System.out.println("Some data files are corrupted. Consider restoring from backup.");
        }
        
        return allValid;
    }
    

    public boolean exportData(String exportPath) {
        try {
            File exportDir = new File(exportPath);
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            String[] files = {"users.txt", "posts.txt", "comments.txt", 
                             "notifications.txt", "bannedwords.txt"};
            
            for (String filename : files) {
                File source = new File(DATA_DIR + filename);
                File dest = new File(exportPath + "/" + filename);
                
                if (source.exists()) {
                    Files.copy(source.toPath(), dest.toPath(), 
                              StandardCopyOption.REPLACE_EXISTING);
                }
            }
            
            System.out.println("Data exported to: " + exportPath);
            return true;
            
        } catch (IOException e) {
            System.err.println("Error exporting data: " + e.getMessage());
            return false;
        }
    }
}