package com.aabid.animedownloader.utils.format;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.NonNull;

class StatementGroup implements Statement {

    @NonNull
    private List<@NonNull Statement> statements;

    @NonNull
    private final DelimeterPair delimeterPair;

    public StatementGroup(@NonNull List<@NonNull Statement> statements, @NonNull DelimeterPair delimeterPair) {
        this.statements = statements;
        this.delimeterPair = delimeterPair;
    }

    @Override
    public String evaluate(Map<String, Object> values) {
        StringBuilder result = new StringBuilder();
        for (Statement statement : statements) {
            result.append(statement.evaluate(values));
        }

        return result.toString();
    }

    @NonNull
    public List<@NonNull Statement> getStatements() {
        return statements;
    }

    public @NonNull DelimeterPair getDelimeterPair() {
        return delimeterPair;
    }
}
