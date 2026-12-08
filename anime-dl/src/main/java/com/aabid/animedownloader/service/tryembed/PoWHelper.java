package com.aabid.animedownloader.service.tryembed;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.abiddarris.common.stream.NullOutputStream;
import com.abiddarris.common.utils.Hash;

import io.roastedroot.quickjs4j.annotations.GuestFunction;
import io.roastedroot.quickjs4j.annotations.Invokables;
import io.roastedroot.quickjs4j.core.Engine;
import io.roastedroot.quickjs4j.core.Runner;

class PoWHelper implements AutoCloseable {

    private static final String POW_PRE_HOOK =
    """
        const pre = %s;

        function pre_batch(start, end) {
            const result = [];
            for (let i = start; i < end; i++) {
                result.push(pre(i));
            }
            return result;
        }
    """;

    private static final int BATCH_SIZE = 4096;
    private static final Logger log = LoggerFactory.getLogger(PoWHelper.class);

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
        this.pre = ProofOfWorkPre_Invokables.create(String.format(POW_PRE_HOOK, pre), runner);
    }

    long solve() {
        return solve(0);
    }

    long solve(int timeout) {
        log.debug("Starting PoW solver with timeout: {} ms", timeout);

        if (timeout == 0) {
            timeout = Integer.MAX_VALUE;
        }

        long iteration = 0;
        long startTime = System.currentTimeMillis();
        boolean running = true;
        while (running) {
            String[] computedPres = pre.pre_batch(iteration, iteration + BATCH_SIZE);
            for (String computedPre : computedPres) {
                if (System.currentTimeMillis() - startTime > timeout) {
                    running = false;
                    break;
                }
                String hash = sha256(computedPre);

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

                if (zb >= bits) {
                    log.debug(
                        "PoW solution found: {} in {} ms",
                        computedPre, System.currentTimeMillis() - startTime
                    );

                    return iteration;
                }

                iteration++;
            }
        }
        log.debug("PoW solver timed out after {} ms", timeout);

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
        String[] pre_batch(long start, long end);
    }
}
