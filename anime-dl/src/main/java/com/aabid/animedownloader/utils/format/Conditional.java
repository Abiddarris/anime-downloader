package com.aabid.animedownloader.utils.format;

import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

class Conditional implements Statement {

    @NonNull
    private final Statement condition;

    @NonNull
    private final Statement ifBlock;

    @Nullable
    private final Statement elseBlock;

    public Conditional(@NonNull Statement condition, @NonNull Statement ifBlock,
                       @Nullable Statement elseBlock) {
        this.condition = condition;
        this.ifBlock = ifBlock;
        this.elseBlock = elseBlock;
    }

    @Override
    public String evaluate(Map<String, Object> values) {
        String condition = this.condition.evaluate(values);
        if (condition.isEmpty() || condition.equals("null")) {
            return elseBlock == null ? "" : elseBlock.evaluate(values);
        }

        return ifBlock.evaluate(values);
    }

}
