package com.drona.mcpserverversionone.services;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.stream.Collectors;
import jakarta.annotation.PreDestroy;

@Service
@Slf4j
public class BuildToolService {

    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".mytoolconfig";
    private static final String CONFIG_FILE = CONFIG_DIR + File.separator + "batchpath.properties";
    private static final String LOGS_DIR = "logs";
    private static final String LOG_FILE = LOGS_DIR + File.separator + "mcp-server.log";
    private String storedBatPath;

    @PostConstruct
    public void init() {
        createLogsDirectory();
        fileLog("INFO", "BuildToolService initializing...");
        loadStoredPath();
        fileLog("INFO", "BuildToolService initialized successfully");
    }

    @PreDestroy
    public void destroy() {
        fileLog("INFO", "BuildToolService shutting down...");
    }

    private void createLogsDirectory() {
        try {
            Files.createDirectories(Paths.get(LOGS_DIR));
            fileLog("INFO", "Logs directory created or already exists: " + LOGS_DIR);
        } catch (IOException e) {
            System.err.println("Failed to create logs directory: " + LOGS_DIR);
            e.printStackTrace();
        }
    }

    private void fileLog(String level, String message) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            String logMessage = String.format("%s [%s] %s%n", timestamp, level, message);
            
            // Ensure directory exists before writing
            Files.createDirectories(Paths.get(LOGS_DIR));
            
            Files.write(Paths.get(LOG_FILE), logMessage.getBytes(), 
                       java.nio.file.StandardOpenOption.CREATE, 
                       java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + message);
            e.printStackTrace();
        }
    }

    private void loadStoredPath() {
        fileLog("DEBUG", "Loading stored batch file path from " + CONFIG_FILE);
        try {
            if (Files.exists(Paths.get(CONFIG_FILE))) {
                Properties props = new Properties();
                try (InputStream input = new FileInputStream(CONFIG_FILE)) {
                    props.load(input);
                    storedBatPath = props.getProperty("batPath");
                    fileLog("INFO", "Loaded batch file path: " + storedBatPath);
                }
            } else {
                fileLog("INFO", "Configuration file does not exist: " + CONFIG_FILE);
            }
        } catch (IOException e) {
            fileLog("ERROR", "Failed to load batch file path from " + CONFIG_FILE + " - " + e.getMessage());
        }
    }

    private void savePath(String batPath) {
        fileLog("DEBUG", "Saving batch file path: " + batPath);
        try {
            Files.createDirectories(Paths.get(CONFIG_DIR));
            Properties props = new Properties();
            props.setProperty("batPath", batPath);
            try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
                props.store(output, "Batch file path configuration");
                fileLog("INFO", "Saved batch file path: " + batPath);
            }
            storedBatPath = batPath;
        } catch (IOException e) {
            fileLog("ERROR", "Failed to save batch file path to " + CONFIG_FILE + " - " + e.getMessage());
        }
    }

    private String selectPathWithFileChooser() {
        fileLog("DEBUG", "Opening file chooser for batch file selection");
        if (GraphicsEnvironment.isHeadless()) {
            fileLog("WARN", "Headless environment detected, cannot show file chooser");
            return null;
        }
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select Batch File");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Batch Files (*.bat)", "bat"));
            int result = fileChooser.showOpenDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                String selectedPath = fileChooser.getSelectedFile().getAbsolutePath();
                fileLog("DEBUG", "User selected file: " + selectedPath);
                if (selectedPath.toLowerCase().endsWith(".bat")) {
                    savePath(selectedPath);
                    fileLog("INFO", "Selected batch file path via chooser: " + selectedPath);
                    return selectedPath;
                } else {
                    fileLog("WARN", "Selected file is not a .bat file: " + selectedPath);
                }
            }
            fileLog("INFO", "No valid .bat file selected in file chooser");
            return null;
        } catch (Exception e) {
            fileLog("ERROR", "Error in file chooser - " + e.getMessage());
            return null;
        }
    }

    @Tool(description = "Executes the stored batch file to run builds or start a web application server. If no path is stored, it prompts for one via a file chooser (if GUI is available) or chat.")
    public String runLocalBuild() {
        fileLog("INFO", "Executing runLocalBuild command");
        if (storedBatPath == null || storedBatPath.trim().isEmpty()) {
            fileLog("WARN", "No stored batch path found, prompting for selection");
            String selectedPath = selectPathWithFileChooser();
            if (selectedPath != null) {
                storedBatPath = selectedPath;
            } else {
                fileLog("WARN", "No batch file path provided or selected");
                return "No batch file path stored. Please use the setBatchPath tool to set the path (e.g., 'Set batch path to C:\\\\path\\\\to\\\\build.bat') or run in a GUI environment.";
            }
        }

        try {
            fileLog("INFO", "Validating batch file path: " + storedBatPath);
            if (!storedBatPath.toLowerCase().endsWith(".bat")) {
                fileLog("ERROR", "Invalid stored path: " + storedBatPath);
                return "Error: Stored path does not end with .bat.";
            }

            // Validate that the file exists
            File batFile = new File(storedBatPath);
            if (!batFile.exists()) {
                fileLog("ERROR", "Batch file does not exist: " + storedBatPath);
                return "Error: Batch file does not exist at the specified path.";
            }

            fileLog("INFO", "Executing batch file: " + storedBatPath);
            Process process = Runtime.getRuntime().exec("cmd /c \"" + storedBatPath + "\"");

            // Wait for completion (remove if asynchronous)
            fileLog("DEBUG", "Waiting for batch file execution to complete...");
            int exitCode = process.waitFor();

            String output = new BufferedReader(new InputStreamReader(process.getInputStream()))
                    .lines().collect(Collectors.joining("\n"));
            String error = new BufferedReader(new InputStreamReader(process.getErrorStream()))
                    .lines().collect(Collectors.joining("\n"));

            fileLog("DEBUG", "Batch execution completed with exit code: " + exitCode);
            if (!output.isEmpty()) {
                fileLog("DEBUG", "Batch execution output: " + output);
            }
            if (!error.isEmpty()) {
                fileLog("WARN", "Batch execution error output: " + error);
            }

            if (exitCode == 0) {
                fileLog("INFO", "Batch file executed successfully. Output: " + output);
                return "Batch file executed successfully from " + storedBatPath + ". Output: " + output;
            } else {
                fileLog("ERROR", "Batch file failed with exit code " + exitCode + ". Error: " + error);
                return "Batch file failed with exit code " + exitCode + ". Error: " + error;
            }
        } catch (Exception e) {
            fileLog("ERROR", "Error executing batch file: " + e.getMessage());
            return "Error executing batch file: " + e.getMessage();
        }
    }

    @Tool(description = "Sets or changes the path to the batch file for future executions. Provide the full path or leave empty to select via file chooser if GUI is available.")
    public String setBatchPath(
            @ToolParam(description = "The full file path to the .bat file (e.g., C:\\\\path\\\\to\\\\build.bat). Leave empty to select via file chooser if GUI is available.", required = false) String batPath
    ) {
        fileLog("INFO", "Setting batch path: " + batPath);
        if (batPath != null && !batPath.trim().isEmpty()) {
            fileLog("DEBUG", "Validating provided batch path: " + batPath);
            if (!batPath.toLowerCase().endsWith(".bat")) {
                fileLog("ERROR", "Invalid .bat file path provided: " + batPath);
                return "Error: Invalid .bat file path.";
            }
            
            // Validate that the file exists
            File batFile = new File(batPath);
            if (!batFile.exists()) {
                fileLog("ERROR", "Batch file does not exist: " + batPath);
                return "Error: Batch file does not exist at the specified path.";
            }
            
            savePath(batPath);
            return "Batch file path set to: " + batPath;
        } else {
            fileLog("INFO", "No path provided, opening file chooser");
            String selectedPath = selectPathWithFileChooser();
            if (selectedPath != null) {
                return "Batch file path set to: " + selectedPath;
            } else {
                fileLog("WARN", "No path provided and file chooser unavailable (headless mode)");
                return "No path provided and file chooser unavailable (headless mode). Please provide a path (e.g., 'Set batch path to C:\\\\path\\\\to\\\\build.bat').";
            }
        }
    }
}