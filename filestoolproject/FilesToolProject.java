
package filestoolproject;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

public class FilesToolProject {

    public static void main(String[] args) {
        
  
        if (args.length == 0) {
            System.out.println("No command provided. Type 'help' to see available commands.");
            return;
        }

        String command = args[0].toLowerCase();

        try {
            switch (command) {

                case "help":
                    help();
                    break;

                case "list":
                    if (args.length < 2) {
                        System.out.println("Usage: list <directory_path>");
                    } else {
                        list(args[1]);
                    }
                    break;

                case "copy":
                    if (args.length < 3) {
                        System.out.println("Usage: copy <source> <destination>");
                    } else {
                        copyFile(args[1], args[2]);
                    }
                    break;

                case "move":
                    if (args.length < 3) {
                        System.out.println("Usage: move <source> <destination>");
                    } else {
                        moveFile(args[1], args[2]);
                    }
                    break;

                case "delete":
                    if (args.length < 2) {
                        System.out.println("Usage: delete <path>");
                    } else {
                        deleteFileOrDirectory(args[1]);
                    }
                    break;

                case "rename":
                    if (args.length < 3) {
                        System.out.println("Usage: rename <file> <new_name>");
                    } else {
                        renameFile(args[1], args[2]);
                    }
                    break;

                default:
                    System.out.println("Unknown command. Type 'help' to see available commands.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //---------------help method---------------//
    /// Displays all supported commands and how to use them
    private static void help() {
        System.out.println("Supported Commands:");
        System.out.println("help                         Show this help message");
        System.out.println("list [directory_path]        List all files in the given directory");
        System.out.println("copy [source] [destination]  Copy file from source to destination");
        System.out.println("move [source] [destination]  Move file from source to destination");
        System.out.println("delete [path]                Delete a file or directory");
        System.out.println("rename [path] [newname]      Rename a file");
    }

    //---------------list method---------------//


public static void list(String PathString) {

    File directory = new File(PathString);

    // Check if the path exists
    if (!directory.exists()) {
        System.out.println("Directory does not exist.");
        return;
    }

    // Ensure the path refers to a directory, not a file
    if (!directory.isDirectory()) {
        System.out.println("The path is not a directory.");
        return;
    }

    // Verify read permission for the directory
    if (!directory.canRead()) {
        System.out.println("Permission denied: cannot read this directory.");
        return;
    }

    // Display directory contents
    System.out.println("Contents of: " + PathString);
    String[] files = directory.list();

    // Handle empty directory case
    if (files == null || files.length == 0) {
        System.out.println("Directory is empty.");
        return;
    }

    // Print each file or subdirectory name
    for (String f : files) {
        System.out.println(f);
    }
}

 
//---------------copy method---------------//

//Copies a file from a source path to a destination path.
public static void copyFile(String sourcePath, String destinationPath) {

    try {
        Path source = Paths.get(sourcePath);
        Path destination = Paths.get(destinationPath);

        // Check if the source file exists
        if (!Files.exists(source)) {
            System.out.println("Error: Source file does not exist.");
            return;
        }

        // Ensure the source is a file, not a directory
        if (Files.isDirectory(source)) {
            System.out.println("Error: Source path is a directory, not a file.");
            return;
        }

        // If destination is a directory, keep the original file name
        if (Files.isDirectory(destination)) {
            destination = destination.resolve(source.getFileName());
        }

        // Copy the file and overwrite if it already exists
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("File copied successfully to: " + destination);

    } catch (IOException e) {
        System.out.println("Error copying file: " + e.getMessage());
    }
}

   
//---------------move method---------------//

public static void moveFile(String sourcePath, String destPath) {

    try {
        Path source = Paths.get(sourcePath);
        Path destination = Paths.get(destPath);

        // Check if the source file exists
        if (!Files.exists(source)) {
            System.err.println("Error: Source file does not exist: " + sourcePath);
            return;
        }

        // Ensure the source is a file, not a directory
        if (Files.isDirectory(source)) {
            System.err.println("Error: Source is a directory. Expected a file.");
            return;
        }

        // If the destination is a directory, keep the original file name
        if (Files.exists(destination) && Files.isDirectory(destination)) {
            destination = destination.resolve(source.getFileName());
        }

        // Create destination directories if they do not exist
        if (destination.getParent() != null && !Files.exists(destination.getParent())) {
            Files.createDirectories(destination.getParent());
        }

        // Move the file and overwrite if it already exists
        Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("File moved successfully.");

    } catch (IOException e) {
        System.err.println("Error moving file: " + e.getMessage());
    }
}

   
//---------------delete method---------------//
public static void deleteFileOrDirectory(String pathString) {

    File file = new File(pathString);

    // Check if the file or directory exists
    if (!file.exists()) {
        System.out.println("File or directory not found: " + pathString);
        return;
    }

    try {
        // If the path is a directory, delete its contents first
        if (file.isDirectory()) {

            File[] files = file.listFiles();

            if (files != null) {
                for (File subFile : files) {
                    deleteFileOrDirectory(subFile.getAbsolutePath());
                }
            }
        }

        // Delete the file or directory
        if (file.delete()) {
            if (file.isDirectory()) {
                System.out.println("Directory deleted successfully: " + pathString);
            } else {
                System.out.println("File deleted successfully: " + pathString);
            }
        } else {
            System.out.println("Failed to delete: " + pathString);
        }

    } catch (Exception e) {
        System.out.println("Error deleting the file: " + e.getMessage());
    }
}

 
//---------------rename method---------------//
public static void renameFile(String filePath, String newName) {

    Path file = Paths.get(filePath);

    // Check if the file exists
    if (!Files.exists(file)) {
        System.out.println("File not found!");
        return;
    }

    // Ensure the path refers to a file, not a directory
    if (Files.isDirectory(file)) {
        System.out.println("The path is a directory, not a file.");
        return;
    }

    // Resolve the new path using the same parent directory
    Path newPath = file.getParent().resolve(newName);

    try {
        // Rename the file by moving it to the new path
        Files.move(file, newPath, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("File renamed successfully!");

    } catch (IOException e) {
        System.out.println("Rename failed: " + e.getMessage());
    }
}
}