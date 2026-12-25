package com.aabid.animedownloader.service.ffmpeg;

import com.aabid.animedownloader.utils.program.AccumulateStreamConsumer;
import com.aabid.animedownloader.utils.program.ArgumentBuilder;
import com.aabid.animedownloader.utils.program.Program;
import com.aabid.animedownloader.utils.program.ProgramInvoker;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class FFmpeg {

    private static final Logger log = LoggerFactory.getLogger(FFmpeg.class);

    private final @NonNull ProgramInvoker invoker;

    public FFmpeg(@NonNull ProgramInvoker invoker) {
        Objects.requireNonNull(invoker, "invoker must not be null");

        this.invoker = invoker;
    }

    public boolean isInstalled() {
        log.debug("Check if ffmpeg is installed");

        try {
            Program program = invoker.invoke(
                    new AccumulateStreamConsumer(),
                    new AccumulateStreamConsumer(),
                    "--help"
            );

            int exitCode = program.getExitCode();
            log.debug("ffmpeg exit code: {}", exitCode);

            if (exitCode != 0) {
                log.warn("ffmpeg expected 0 exit. got: {}", exitCode);
            }

            return exitCode == 0;
        } catch (IOException e) {
            log.debug("IOException occurs while invoking ffmpeg", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Thread was interrupted while waiting ffmpeg to exit");
        }
        return false;
    }

    public void convertMpegtsToMp4(Path source, Path dest) throws FFmpegNotFoundException {
        AccumulateStreamConsumer errorStream = new AccumulateStreamConsumer();
        ArgumentBuilder argumentBuilder = new ArgumentBuilder()
                .addOption("-f", "mpegts")
                .addOption("-i", source.toFile().getAbsolutePath())
                .addOption("-c", "copy")
                .setPositionalArguments(dest.toFile().getAbsolutePath());
        try {
            Program program = invoker.invoke(new AccumulateStreamConsumer(), errorStream, argumentBuilder.build());
            int exitCode = program.getExitCode();
            if (exitCode != 0) {
                throw new FFmpegException("ffmpeg exit with non zero code (" + exitCode + "): " + errorStream.toString());
            }
        } catch (IOException e) {
            throw new FFmpegNotFoundException("FFmpeg not found", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public void mergeAudioAndVideoStream(@NonNull Path videoStream, @NonNull Path audioStream, @NonNull Path dest) throws FFmpegNotFoundException {
        AccumulateStreamConsumer errorStream = new AccumulateStreamConsumer();
        ArgumentBuilder argumentBuilder = new ArgumentBuilder()
            .addOption("-i", "file:" + videoStream.toFile().getAbsolutePath())
            .addOption("-i", "file:" + audioStream.toFile().getAbsolutePath())
            .addOption("-map", "0:v:0")
            .addOption("-map", "1:a:0")
            .addOption("-c", "copy")
            .setPositionalArguments("file:" + dest.toFile().getAbsolutePath());
        try {
            Program program = invoker.invoke(new AccumulateStreamConsumer(), errorStream, argumentBuilder.build());
            int exitCode = program.getExitCode();
            if (exitCode != 0) {
                throw new FFmpegException("ffmpeg exit with non zero code (" + exitCode + "): " + errorStream.toString());
            }
        } catch (IOException e) {
            throw new FFmpegNotFoundException("FFmpeg not found", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
