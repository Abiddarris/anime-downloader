/***********************************************************************************
 * Copyright 2024-2025 Abiddarris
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
 ***********************************************************************************/
package com.aabid.animedownloader.utils;

import com.aabid.animedownloader.utils.CellStyle.Border;
import com.aabid.animedownloader.utils.CellStyle.Padding;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class TableUI {

    private final Map<Integer, Map<Integer, Cell>> cells = new HashMap<>();

    private @NonNull CellStyle defaultStyle = new CellStyle();

    public void setText(int row, int column, @Nullable String text) {
        setText(row, column, text, null);
    }

    public void setText(int row, int column, @Nullable String text, @Nullable CellStyle style) {
        if (text == null) text = "";

        setTextInternal(row, column, text, style);
    }

    private void setTextInternal(int row, int column, @NonNull String text, @Nullable CellStyle style) {
        Cell cell = getCellInternal(row, column);
        cell.setText(text);

        if (style != null) cell.style = style;
    }

    private Cell getCellInternal(int row, int column) {
        Map<Integer, Cell> columns = cells.computeIfAbsent(row, (k) -> new HashMap<>());
        return columns.computeIfAbsent(column, (k) -> new Cell("", defaultStyle));
    }

    public @NonNull CellStyle getDefaultStyle() {
        return defaultStyle;
    }

    public void setDefaultStyle(@NonNull CellStyle defaultStyle) {
        this.defaultStyle = defaultStyle;
    }

    public int getRowLength() {
        return cells.keySet()
            .stream()
            .mapToInt(v -> v)
            .max()
            .orElse(-1) + 1;
    }

    public int getColumnLength() {
        return cells.values()
            .stream()
            .flatMap(v -> v.keySet().stream())
            .mapToInt(v -> v)
            .max()
            .orElse(-1) + 1;
    }

    @Override
    public String toString() {
        Map<Integer, StringBuilder> strings = new HashMap<>();
        int rowLength = getRowLength();
        int columnLength = getColumnLength();
        int line = 0;

        for (int row = 0; row < rowLength; row++) {
            int rowHeight = getRowHeight(row);
            for (int column = 0; column < columnLength; column++) {
                int internalHeight = 0;
                int columnWidth = getColumnWidth(column);
                Cell cell = getCellInternal(row, column);
                CellStyle style = cell.getStyle();
                Padding padding = style.getPadding();
                Border border = style.getBorder();

                if (!border.getBorderTop().isBlank()) {
                    StringBuilder builder = strings.computeIfAbsent(
                        line + (internalHeight++), k -> new StringBuilder());
                    builder.append(border.getBorderTop().repeat(columnWidth));
                }

                for (int i = 0; i < padding.getPaddingTop(); i++) {
                    StringBuilder builder = strings.computeIfAbsent(
                            line + (internalHeight++), k -> new StringBuilder());
                    builder.append(" ".repeat(columnWidth));
                }

                for (String lineText : cell.getLines()) {
                    StringBuilder builder = strings.computeIfAbsent(
                        line + (internalHeight++), k -> new StringBuilder());
                    builder.append(border.getBorderLeft());
                    builder.append(" ".repeat(padding.getPaddingLeft()));
                    builder.append(lineText);
                    builder.append(" ".repeat(padding.getPaddingRight()));
                    builder.append(" ".repeat(columnWidth - lineText.length() -
                        border.getBorderLeft().length() - border.getBorderRight().length() - padding.getPaddingLeft() -
                        padding.getPaddingRight()));
                    builder.append(border.getBorderRight());
                }

                int paddingBottom = rowHeight - internalHeight;
                if (!border.getBorderBottom().isBlank()) {
                    paddingBottom--;
                }

                for (int i = 0; i < paddingBottom; i++) {
                    StringBuilder builder = strings.computeIfAbsent(
                            line + (internalHeight++), k -> new StringBuilder());
                    int pad = columnWidth;
                    if (!border.getBorderLeft().isBlank()) {
                        pad--;
                        builder.append(border.getBorderLeft());
                    }

                    if (!border.getBorderRight().isBlank()) {
                        pad--;
                    }

                    builder.append(" ".repeat(pad));

                    builder.append(border.getBorderLeft());
                }

                if (!border.getBorderBottom().isBlank()) {
                    StringBuilder builder = strings.computeIfAbsent(
                        line + (internalHeight++), k -> new StringBuilder());
                    builder.append(border.getBorderBottom().repeat(columnWidth));
                }
            }
            line += rowHeight;
        }

        return IntStream.range(0, line)
            .mapToObj(strings::get)
            .collect(Collectors.joining("\n"));
    }

    private int getRowHeight(int row) {
        int columnHeight = getColumnLength();
        int height = 0;
        for (int column = 0; column < columnHeight; column++) {
            Cell cell = getCellInternal(row, column);
            height = Math.max(height, cell.getHeight());
        }
        return height;
    }

    private int getColumnWidth(int column) {
        int rowLength = getRowLength();
        int width = 0;
        for (int row = 0; row < rowLength; row++) {
            Cell cell = getCellInternal(row, column);
            width = Math.max(width, cell.getWidth());
        }
        return width;
    }

    private static class Cell {

        private @NonNull String[] lines;
        private @NonNull CellStyle style;

        public Cell(@NonNull String text, @NonNull CellStyle style) {
            this.lines = text.split("\n");
            this.style = style;
        }

        public void setText(@NonNull String text) {
            this.lines = text.split("\n");
        }

        public @NonNull String[] getLines() {
            return lines;
        }

        public @NonNull CellStyle getStyle() {
            return style;
        }

        public int getWidth() {
            Padding padding = style.getPadding();
            Border border = style.getBorder();

            int width = Stream.of(lines)
                .mapToInt(String::length)
                .max()
                .orElse(0);
            return border.getBorderLeft().length()  + padding.getPaddingLeft() + width +
                padding.getPaddingRight() + border.getBorderRight().length();
        }

        public int getHeight() {
            Padding padding = style.getPadding();
            Border border = style.getBorder();

            return border.getBorderTop().length() + padding.getPaddingTop() + lines.length +
                padding.getPaddingBottom() + border.getBorderBottom().length();
        }
    }

}