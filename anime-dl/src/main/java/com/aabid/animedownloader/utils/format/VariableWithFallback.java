package com.aabid.animedownloader.utils.format;

import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;

class VariableWithFallback implements Variable {

    @NonNull
    private final Statement statement;

    VariableWithFallback(@NonNull List<@NonNull TransformableVariable> variables) {
        if (variables.isEmpty()) {
            statement = new Literal("");
            return;
        }

        if (variables.size() == 1) {
            statement = variables.get(0);
            return;
        }

        Statement previousStatement = variables.get(variables.size() - 1);
        for (int i = variables.size() - 2; i >= 0; i--) {
            Statement statement = variables.get(i);
            previousStatement = new Conditional(statement, statement, previousStatement);
        }
        this.statement = previousStatement;
    }

    @Override
    public String evaluate(Map<String, Object> values) {
        return statement.evaluate(values);
    }
}
