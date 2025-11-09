package com.neurosync.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
@Slf4j
public class TodoExtractionService {
    
    @Value("${todo.scan.paths:./}")
    private String scanPaths;
    
    private static final Pattern TODO_PATTERN = Pattern.compile(
            "(?i)(?:TODO|FIXME|XXX|HACK|NOTE|BUG|OPTIMIZE):\\s*(.+?)(?:\n|$)",
            Pattern.MULTILINE
    );
    
    private static final String[] CODE_EXTENSIONS = {
            ".java", ".ts", ".tsx", ".js", ".jsx", ".py", ".go", ".rs", ".cpp", ".c", ".h"
    };
    
    public List<String> extractTodos(String basePath) {
        List<String> todos = new ArrayList<>();
        Path rootPath = Paths.get(basePath);
        
        if (!Files.exists(rootPath)) {
            log.warn("Path does not exist: {}", basePath);
            return todos;
        }
        
        try (Stream<Path> paths = Files.walk(rootPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(this::isCodeFile)
                    .forEach(file -> {
                        try {
                            String content = Files.readString(file);
                            Matcher matcher = TODO_PATTERN.matcher(content);
                            while (matcher.find()) {
                                String todo = matcher.group(1).trim();
                                String relativePath = rootPath.relativize(file).toString();
                                todos.add(String.format("[%s] %s", relativePath, todo));
                            }
                        } catch (IOException e) {
                            log.debug("Error reading file {}: {}", file, e.getMessage());
                        }
                    });
        } catch (IOException e) {
            log.error("Error scanning for TODOs", e);
        }
        
        return todos;
    }
    
    private boolean isCodeFile(Path file) {
        String fileName = file.getFileName().toString().toLowerCase();
        for (String ext : CODE_EXTENSIONS) {
            if (fileName.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
}

