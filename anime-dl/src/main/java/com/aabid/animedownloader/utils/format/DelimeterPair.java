package com.aabid.animedownloader.utils.format;

class DelimeterPair {

    private final char opening;
    private final char closing;

    public DelimeterPair(char opening, char closing) {
        this.opening = opening;
        this.closing = closing;
    }

    public char getOpening() {
        return opening;
    }

    public char getClosing() {
        return closing;
    }
}
