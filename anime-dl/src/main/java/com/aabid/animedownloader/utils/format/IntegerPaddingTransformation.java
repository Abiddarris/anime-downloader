package com.aabid.animedownloader.utils.format;

import com.google.common.base.Strings;
import org.jspecify.annotations.NonNull;

import java.math.BigInteger;

class IntegerPaddingTransformation implements Transformation {

    private final int padding;

    IntegerPaddingTransformation(int padding) {
        this.padding = padding;
    }

    @Override
    public @NonNull String apply(@NonNull String value) {
        boolean negative;
        try {
            BigInteger bigInteger = new BigInteger(value);
            negative = bigInteger.compareTo(new BigInteger("0")) < 0;
            value = bigInteger.abs().toString();
        } catch (NumberFormatException e) {
            return value;
        }

        int paddingToAdd = negative ? padding - 1 : padding;
        String formatted = Strings.padStart(value, paddingToAdd, '0');
        return negative ? '-' + formatted : formatted;
    }
}
