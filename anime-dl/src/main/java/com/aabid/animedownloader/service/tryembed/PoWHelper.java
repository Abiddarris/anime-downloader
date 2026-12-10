package com.aabid.animedownloader.service.tryembed;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.jspecify.annotations.NonNull;

import com.abiddarris.common.stream.NullOutputStream;
import com.abiddarris.common.utils.Hash;

import io.roastedroot.quickjs4j.annotations.GuestFunction;
import io.roastedroot.quickjs4j.annotations.Invokables;
import io.roastedroot.quickjs4j.core.Engine;
import io.roastedroot.quickjs4j.core.Runner;

class PoWHelper implements AutoCloseable{

    private @NonNull ProofOfWorkPre pre;
    private @NonNull Runner runner;

    private int bits;

    @SuppressWarnings("null")
    public PoWHelper(@NonNull String pre, int bits) {
        this.bits = bits;

        Engine engine = Engine.builder()
            .addInvokables(ProofOfWorkPre_Invokables.toInvokables())
            .build();

        runner = Runner.builder().withEngine(engine).build();
        this.pre = ProofOfWorkPre_Invokables.create("const pre=" + pre, runner);
    }

    long solve() {
        return solve(0);
    }

    long solve(int timeout) {
        if (timeout == 0) {
            timeout = Integer.MAX_VALUE;
        }

        long iteration = 0;
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < timeout) {
            String hash = sha256(pre.pre(iteration));
            int zb = 0;
            for (int i = 0; i < hash.length(); i++) {
                int v = Integer.parseInt(hash.substring(i, i + 1), 16);
                if (v == 0) {
                    zb += 4;
                    continue;
                }
                zb += v < 2 ? 3 : v < 4 ? 2 : v < 8 ? 1 : 0;
                break;
            }
            if (zb >= bits)
                return iteration;

            iteration++;
        }
        return -1; // Timeout
    }

    private static String sha256(String input) {
        try {
            return Hash.createHashingFrom(new ByteArrayInputStream(input.getBytes()), new NullOutputStream());
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to compute SHA-256 hash", e);
        }
    }

    @Override
    public void close() {
        runner.close();
    }

    @Invokables("pow_pre")
    static interface ProofOfWorkPre {

        @GuestFunction
        String pre(long iteration);
    }
}
