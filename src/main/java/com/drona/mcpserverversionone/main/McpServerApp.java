package com.drona.mcpserverversionone.main;

import com.drona.mcpserverversionone.services.BuildToolService;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@SpringBootApplication
@ComponentScan(basePackages = {"com.drona.mcpserverversionone"})
public class McpServerApp {

    private static final String LOGS_DIR = "logs";
    private static final String LOG_FILE = LOGS_DIR + File.separator + "mcp-server.log";

    public static void main(String[] args) {
        createLogsDirectory();
        fileLog("INFO", "Starting MCP Server Version One...");
        SpringApplication.run(McpServerApp.class, args);
        fileLog("INFO", "MCP Server Version One started successfully");
    }

    private static void createLogsDirectory() {
        try {
            Files.createDirectories(Paths.get(LOGS_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create logs directory: " + LOGS_DIR);
            e.printStackTrace();
        }
    }

    private static void fileLog(String level, String message) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            String logMessage = String.format("%s [%s] %s%n", timestamp, level, message);
            
            // Ensure directory exists before writing
            Files.createDirectories(Paths.get(LOGS_DIR));
            
            Files.write(Paths.get(LOG_FILE), logMessage.getBytes(), 
                       StandardOpenOption.CREATE, 
                       StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + message);
            e.printStackTrace();
        }
    }

    @Bean
    public ToolCallbackProvider toolCallbackProvider(BuildToolService buildToolService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(buildToolService)
                .build();
    }
}