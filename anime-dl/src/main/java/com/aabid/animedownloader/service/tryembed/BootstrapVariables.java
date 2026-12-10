package com.aabid.animedownloader.service.tryembed;

import org.jspecify.annotations.NonNull;

class BootstrapVariables {

    @NonNull
    private final String bootstrapTicket;

    @NonNull
    private final String teKey;

    @NonNull
    private final String powPre;

    private final int powBits;

    BootstrapVariables(@NonNull String bootstrapTicket, @NonNull String teKey, @NonNull String powPre, int powBits) {
        this.bootstrapTicket = bootstrapTicket;
        this.teKey = teKey;
        this.powPre = powPre;
        this.powBits = powBits;
    }

    @NonNull
    public String getBootstrapTicket() {
        return bootstrapTicket;
    }

    @NonNull
    public String getTeKey() {
        return teKey;
    }

    @NonNull
    public String getPowPre() {
        return powPre;
    }

    public int getPowBits() {
        return powBits;
    }


}
