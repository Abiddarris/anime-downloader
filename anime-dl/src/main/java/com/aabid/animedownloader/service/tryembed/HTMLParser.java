package com.aabid.animedownloader.service.tryembed;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

class HTMLParser {

    static final String POW_BITS = "window.POW_BITS";
    static final String POW_PRE = "window.POW_PRE";
    static final String BOOTSTRAP_TICKET = "window.BOOTSTRAP_TICKET";
    static final String TE_KEY = "window.__TE_KEY";

    static int requiredVariableDefinitionAsInt(@NonNull String source, @NonNull String variableName) {
        String value = requiredVariableDefinition(source, variableName);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(variableName + " is not a valid integer: " + value);
        }
    }

    @NonNull
    static String requiredVariableDefinition(@NonNull String source, @NonNull String variableName) {
        String value = findVariableDefinition(source, variableName);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(variableName + " not found");
        }
        return value;
    }

    /**
     * Extracts the right-hand side of `<name> = <value>;` for numbers, quoted
     * strings,
     * or `function(...) { ... }` expressions.
     */
    @Nullable
    static String findVariableDefinition(@NonNull String source, @NonNull String name) {
        int searchFrom = 0;
        while (searchFrom < source.length()) {
            int nameIdx = source.indexOf(name, searchFrom);
            if (nameIdx < 0) {
                return null;
            }

            // Ensure we didn't match a suffix of another identifier (e.g. MY_POW_BITS)
            if (nameIdx > 0 && isIdentifierChar(source.charAt(nameIdx - 1))) {
                searchFrom = nameIdx + name.length();
                continue;
            }

            int pos = skipWhitespace(source, nameIdx + name.length());
            if (pos >= source.length() || source.charAt(pos) != '=') {
                searchFrom = nameIdx + name.length();
                continue;
            }

            pos = skipWhitespace(source, pos + 1);
            if (pos >= source.length()) {
                return null;
            }

            char first = source.charAt(pos);
            if (first == '"' || first == '\'') {
                int endQuote = findClosingQuote(source, pos + 1, first);
                return endQuote < 0 ? null : source.substring(pos + 1, endQuote);
            }

            // Read until ';' while respecting braces, brackets, parens, and strings
            int braceDepth = 0;
            int parenDepth = 0;
            int bracketDepth = 0;
            boolean inSingle = false;
            boolean inDouble = false;
            boolean inTemplate = false;
            boolean escaped = false;

            for (int i = pos; i < source.length(); i++) {
                char ch = source.charAt(i);

                if (escaped) {
                    escaped = false;
                    continue;
                }
                if (ch == '\\' && (inSingle || inDouble || inTemplate)) {
                    escaped = true;
                    continue;
                }

                if (inSingle) {
                    if (ch == '\'')
                        inSingle = false;
                    continue;
                }
                if (inDouble) {
                    if (ch == '"')
                        inDouble = false;
                    continue;
                }
                if (inTemplate) {
                    if (ch == '`')
                        inTemplate = false;
                    continue;
                }

                if (ch == '\'')
                    inSingle = true;
                else if (ch == '"')
                    inDouble = true;
                else if (ch == '`')
                    inTemplate = true;
                else if (ch == '{')
                    braceDepth++;
                else if (ch == '}')
                    braceDepth--;
                else if (ch == '(')
                    parenDepth++;
                else if (ch == ')')
                    parenDepth--;
                else if (ch == '[')
                    bracketDepth++;
                else if (ch == ']')
                    bracketDepth--;
                else if (ch == ';' && braceDepth == 0 && parenDepth == 0 && bracketDepth == 0) {
                    return source.substring(pos, i).trim();
                }
            }

            return source.substring(pos).trim();
        }

        return null;
    }

    private static int findClosingQuote(String s, int start, char quote) {
        boolean escaped = false;
        for (int i = start; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (ch == '\\') {
                escaped = true;
                continue;
            }
            if (ch == quote) {
                return i;
            }
        }
        return -1;
    }

    private static int skipWhitespace(String s, int idx) {
        while (idx < s.length() && Character.isWhitespace(s.charAt(idx))) {
            idx++;
        }
        return idx;
    }

    private static boolean isIdentifierChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '_' || ch == '$';
    }
}
