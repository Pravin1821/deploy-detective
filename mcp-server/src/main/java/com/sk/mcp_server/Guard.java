package com.sk.mcp_server;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class Guard {

    private static final Pattern SECRET = Pattern.compile(
            "(?i)(password|secret|token|api[_-]?key)(\\s*[=:]\\s*)\\S+");
    private static final Pattern INJECTION = Pattern.compile(
            "(?i)(ignore|disregard|forget).{0,40}(instructions|prompt|rules)");

    public static String clean(String text) {
        return text.lines()
                .map(line -> INJECTION.matcher(line).find()
                        ? "[removed suspicious line]"
                        : SECRET.matcher(line).replaceAll("$1$2****"))
                .collect(Collectors.joining("\n"));
    }
}