package com.sk.mcp_server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IncidentTools {

    private final Path repo;

    public IncidentTools(@Value("${app.repo-path}") String repoPath) {
        this.repo = Path.of(repoPath);
    }

    @McpTool(description = "Search the checkout service logs for a keyword")
    public String searchLogs(
            @McpToolParam(description = "e.g. Exception") String keyword) throws IOException {
        List<String> lines = Files.readAllLines(repo.resolve("sample-app/logs/app.log"));
        for (int i = lines.size() - 1; i >= 0; i--) { // newest first
            if (lines.get(i).contains(keyword)) {
                return String.join("\n",
                        lines.subList(i, Math.min(i + 8, lines.size())));
            }
        }
        return "No matching log lines";
    }

    @McpTool(description = "Show the latest code changes to the checkout service")
    public String getRecentChanges() throws IOException {
        Process p = new ProcessBuilder(
                "git", "log", "-p", "-n", "2", "--", "sample-app/src/main")
                .directory(repo.toFile())
                .redirectErrorStream(true)
                .start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String safe = Guard.clean(out);
        return safe.substring(0, Math.min(safe.length(), 3000));
    }
}