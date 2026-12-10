package com.github.wellingtonmtm.youtubedownloader.cli;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.function.Consumer;

@Component
public class ExternalProcessExecutor {
    public int execute(List<String> command, Consumer<String> onLogLine) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (onLogLine != null) {
                    onLogLine.accept(line);
                }
            }
        }
        return process.waitFor();
    }
}
