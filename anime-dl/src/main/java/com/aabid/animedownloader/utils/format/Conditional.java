package com.aabid.animedownloader.utils.format;

import java.util.Map;

import org.jspecify.annotations.NonNull;

class Conditional implements Statement {

    @NonNull
    private Statement condition;

    @NonNull
    private StatementGroup statement;

    public Conditional(@NonNull Statement condition, @NonNull StatementGroup statement) {
        this.condition = condition;
        this.statement = statement;
    }

    @Override
    public String evaluate(Map<String, Object> values) {
        String condition = this.condition.evaluate(values);
        if (condition.isEmpty() || condition.equals("null")) {
            return "";
        }

        return statement.evaluate(values);
    }

}
