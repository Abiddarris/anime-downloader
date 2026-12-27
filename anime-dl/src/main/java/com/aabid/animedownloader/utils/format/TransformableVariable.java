/*
 * Copyright 2026 Aabid Darris
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.aabid.animedownloader.utils.format;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.NonNull;

import com.aabid.animedownloader.utils.format.JustifyTransformation.Justify;

class TransformableVariable implements Variable {

    @NonNull
    private final String variableName;

    @NonNull
    private final List<Transformation> transformations;

    @SuppressWarnings("null")
    public TransformableVariable(String variableName) {
        String[] components = variableName.split(":");
        this.variableName = components[0];
        if (!this.variableName.matches("^[A-Za-z_]+$")) {
            throw new IllegalArgumentException("Variable name must contain only letters and underscores");
        }

        this.transformations = createTransformations(components);
    }

    private List<Transformation> createTransformations(String[] components) {
        List<Transformation> transformations = new ArrayList<>();
        for (int i = 1; i < components.length; i++) {
            String component = components[i];
            if (component.equals("upper")) {
                transformations.add(CaseTransformation.UPPER);
                continue;
            } else if (component.equals("lower")) {
                transformations.add(CaseTransformation.LOWER);
                continue;
            }

            if (!component.equals("0") && component.startsWith("0")) {
                String rawComponent = component;
                component = component.substring(1);
                if (component.startsWith("0")) {
                    throw new IllegalArgumentException(
                        "Invalid zero-padding transformation '" + rawComponent + "': duplicate leading zero is not allowed"
                    );
                }

                try {
                    int length = Integer.parseInt(component);
                    if (length < 0) {
                        throw new IllegalArgumentException(
                            "Invalid zero-padding width in '" + rawComponent + "': width " + length + " must be non-negative"
                        );
                    }

                    transformations.add(new IntegerPaddingTransformation(length));
                    continue;
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                        "Invalid zero-padding transformation '" + rawComponent + "': expected an integer width",
                        e
                    );
                }
            }

            try {
                Justify justify = null;
                if (component.startsWith("<")) {
                    component = component.substring(1);
                    justify = Justify.LEFT;
                } else if (component.startsWith(">")) {
                    component = component.substring(1);
                    justify = Justify.RIGHT;
                }

                int length = Integer.parseInt(component);
                if (length < 0) {
                    throw new IllegalArgumentException("width transformation should be positive");
                }

                if (justify == null)
                    transformations.add(new MaxWidthTransformation(length));
                else
                    transformations.add(new JustifyTransformation(length, justify));
                continue;
            } catch (NumberFormatException ignored) {
            }

            throw new IllegalArgumentException("Unknown specifier: " + component);
        }

        checkNoTwoCaseTransformations(transformations);
        checkNoTwoWidthTransformations(transformations);
        checkNoTwoIntegerPaddingTransformations(transformations);
        checkNoOnlyIntegerPaddingTransformationsIfPresent(transformations);

        return transformations;
    }

    private void checkNoOnlyIntegerPaddingTransformationsIfPresent(List<Transformation> transformations) {
        if (transformations.stream().noneMatch(t -> t instanceof IntegerPaddingTransformation)) {
            return;
        }

        if (transformations.size() >= 2) {
            throw new IllegalArgumentException(
                "Integer padding cannot be combined with other transformations"
            );
        }
    }

    private void checkNoTwoIntegerPaddingTransformations(List<Transformation> transformations) {
        if (transformations.stream()
            .filter(t -> t instanceof IntegerPaddingTransformation)
            .count() > 1) {
            throw new IllegalArgumentException("only one width transformation can be specified");
        }
    }


    private void checkNoTwoWidthTransformations(List<Transformation> transformations) {
        if (transformations.stream()
                .filter(t -> t instanceof WidthTransformation)
                .count() > 1) {
            throw new IllegalArgumentException("only one width transformation can be specified");
        }
    }

    private void checkNoTwoCaseTransformations(List<Transformation> transformations) {
        if (transformations.stream()
            .filter(t -> t instanceof CaseTransformation)
            .count() > 1) {
            throw new IllegalArgumentException("upper and lower are mutually exclusive");
        }
    }

    @SuppressWarnings("null")
    @Override
    public String evaluate(Map<String, Object> values) {
        String value = Objects.toString(values.get(variableName));
        for (Transformation transformation : transformations) {
            value = transformation.apply(value);
        }
        return value;
    }

}