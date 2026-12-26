package com.aabid.animedownloader.utils;

import org.jspecify.annotations.NonNull;

public class CellStyle {

    private @NonNull Padding padding;
    private @NonNull Border border;

    public CellStyle() {
        this(new Padding(), new Border());
    }

    public CellStyle(@NonNull Padding padding, @NonNull Border border) {
        this.padding = padding;
        this.border = border;
    }

    public @NonNull Border getBorder() {
        return border;
    }

    public @NonNull Padding getPadding() {
        return padding;
    }

    public void setBorder(@NonNull Border border) {
        this.border = border;
    }

    public void setPadding(@NonNull Padding padding) {
        this.padding = padding;
    }

    public static class Padding {

        private int paddingLeft;
        private int paddingRight;
        private int paddingBottom;
        private int paddingTop;

        public Padding() {
            this(0, 3, 0, 0);
        }

        public Padding(int paddingLeft, int paddingRight, int paddingBottom, int paddingTop) {
            this.paddingLeft = paddingLeft;
            this.paddingRight = paddingRight;
            this.paddingBottom = paddingBottom;
            this.paddingTop = paddingTop;
        }

        public int getPaddingLeft() {
            return paddingLeft;
        }

        public void setPaddingLeft(int paddingLeft) {
            this.paddingLeft = paddingLeft;
        }

        public int getPaddingRight() {
            return paddingRight;
        }

        public void setPaddingRight(int paddingRight) {
            this.paddingRight = paddingRight;
        }

        public int getPaddingBottom() {
            return paddingBottom;
        }

        public void setPaddingBottom(int paddingBottom) {
            this.paddingBottom = paddingBottom;
        }

        public int getPaddingTop() {
            return paddingTop;
        }

        public void setPaddingTop(int paddingTop) {
            this.paddingTop = paddingTop;
        }
    }

    public static class Border {

        private @NonNull String borderLeft;
        private @NonNull String borderRight;
        private @NonNull String borderBottom;
        private @NonNull String borderTop;

        public Border() {
            this("", "", "", "");
        }

        public Border(@NonNull String borderLeft, @NonNull String borderRight, @NonNull String borderBottom,
                      @NonNull String borderTop) {
            this.borderLeft = borderLeft;
            this.borderRight = borderRight;
            this.borderBottom = borderBottom;
            this.borderTop = borderTop;
        }

        public @NonNull String getBorderLeft() {
            return borderLeft;
        }

        public void setBorderLeft(@NonNull String borderLeft) {
            this.borderLeft = borderLeft;
        }

        public @NonNull String getBorderRight() {
            return borderRight;
        }

        public void setBorderRight(@NonNull String borderRight) {
            this.borderRight = borderRight;
        }

        public @NonNull String getBorderBottom() {
            return borderBottom;
        }

        public void setBorderBottom(@NonNull String borderBottom) {
            this.borderBottom = borderBottom;
        }

        public @NonNull String getBorderTop() {
            return borderTop;
        }

        public void setBorderTop(@NonNull String borderTop) {
            this.borderTop = borderTop;
        }
    }
}
