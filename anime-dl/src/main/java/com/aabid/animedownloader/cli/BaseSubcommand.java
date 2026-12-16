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
package com.aabid.animedownloader.cli;

import static picocli.CommandLine.Help.Ansi.AUTO;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.Callable;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aabid.animedownloader.cli.mixin.LoggingMixIn;
import com.aabid.animedownloader.cli.mixin.TimeoutMixIn;
import com.aabid.animedownloader.service.animedl.ProgramConfiguration;
import com.aabid.animedownloader.service.animedl.ProgramConfiguration.Builder;
import com.aabid.animedownloader.service.animedl.ProgramServices;
import com.aabid.animedownloader.service.animedl.ProgramServicesFactory;

import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(usageHelpAutoWidth = true)
abstract class BaseSubcommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(BaseSubcommand.class);

    @Spec
    private CommandSpec spec;

    @Mixin
    private LoggingMixIn loggingMixIn;

    @Mixin
    private TimeoutMixIn timeoutMixIn;

    @NonNull
    private ProgramServicesFactory factory;

    private PrintWriter out;
    private PrintWriter err;

    public BaseSubcommand(@NonNull ProgramServicesFactory factory) {
        this.factory = factory;
    }

    @Override
    public Integer call() throws Exception {
        loggingMixIn.configureLogging();

        ProgramConfiguration.Builder builder = ProgramConfiguration.builder();
        builder.err(spec.commandLine().getErr());
        builder.out(spec.commandLine().getOut());

        timeoutMixIn.applyConfiguration(builder);
        this.applyConfiguration(builder);

        ProgramServices services = factory.apply(builder.build());
        this.err = services.getErr();
        this.out = services.getOut();

        try {
            return start(services);
        } catch (UnknownHostException e) {
            printError("Unable to reach the server. Please check your internet connection and try again.");
            printStackTrace(e);
        } catch (ConnectException e) {
            printError(
                "Unable to connect to the server. Please check your internet connection, " +
                "verify the service is online, and ensure no firewall or proxy is blocking access. " +
                "If the problem continues, try again later."
            );
            printStackTrace(e);
        } catch (SocketTimeoutException e) {
            printError(
                """
                The operation timed out.
                - If connecting to the server took too long, try increasing --connect-timeout
                - If waiting for a response took too long, try increasing --read-timeout
                - If sending the request took too long, try increasing --write-timeout
                Please adjust as needed and try again.
                """
            );
            printStackTrace(e);
        } catch (IOException e) {
            printError(
                String.format(
                    """
                    An I/O error occurred: %s

                    This error comes from an IOException, which is a general indicator of
                    input/output problems. For more context about and where this occurred,
                    consider running the command with the --verbose flag.
                    """,
                    e.getMessage()
                )
            );
            printStackTrace(e);
        } catch (Exception e) {
            printError(String.format(
                """
                An unexpected error occurred: %s
                Please report this issue at:
                https://github.com/Abiddarris/anime-downloader/issues
                Use --verbose to print the full stack trace when reporting.
                """, e.toString()
            ));
            printStackTrace(e);
        }

        return 1;
    }

    protected void applyConfiguration(Builder builder) {
    }

    protected CommandSpec getSpec() {
        return spec;
    }

    protected PrintWriter getOut() {
        return out;
    }

    protected PrintWriter getErr() {
        return err;
    }

    protected abstract int start(@NonNull ProgramServices services) throws Exception;

    protected void printStackTrace(Throwable throwable) {
        log.debug("Detailed Stacktrace: ", throwable);
    }

    protected void printError(String message) {
        String[] lines = message.split("\n");
        for (String line : lines) {
            err.println(AUTO.string("@|red,bold [ERROR]: " + line + "|@"));
        }
    }

    protected void printWarning(String message) {
        String[] lines = message.split("\n");
        for (String line : lines) {
            err.println(AUTO.string("@|yellow,bold [WARNING]: " + line + "|@"));
        }
    }
}