package com.github.wellingtonmtm.youtubedownloader.service;

import com.github.wellingtonmtm.youtubedownloader.cli.ExternalProcessExecutor;
import com.github.wellingtonmtm.youtubedownloader.dto.VideoMetadata;
import com.github.wellingtonmtm.youtubedownloader.model.VideoQuality;
import com.github.wellingtonmtm.youtubedownloader.util.DownloadProgressParser;
import com.github.wellingtonmtm.youtubedownloader.util.ProgressParser;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Service
public class MediaService {
    private final ExternalProcessExecutor externalProcessExecutor;

    public MediaService (ExternalProcessExecutor externalProcessExecutor) {
        this.externalProcessExecutor = externalProcessExecutor;
    }

    public void downloadToMp4(String url, Path outputDir, VideoQuality quality, Consumer<Double> onProgress) throws IOException, InterruptedException {
        validateFolder(outputDir);
        DownloadProgressParser parser = new DownloadProgressParser();
        List<String> command = List.of(
                "yt-dlp", "--newline", "-f", quality.getFormatSelector(),
                "--merge-output-format", "mp4", "-o", outputDir.resolve("%(title)s.%(ext)s").toString(),
                url);
        List<String> logs = new ArrayList<>();
        int exitCode = externalProcessExecutor.execute(command, line -> {logs.add(line); parser.parseLine(line, onProgress);});
        if (exitCode != 0) {
            String details = logs.isEmpty() ? "Sem detalhes" : logs.get(logs.size() - 1);
            throw new RuntimeException("Falha no download do vídeo. Código de saída: " + exitCode + " - " + details);
        }
    }

    public void downloadToMp3(String url, Path outputDir, Consumer<Double> onProgress) throws IOException, InterruptedException {
        validateFolder(outputDir);
        DownloadProgressParser parser = new DownloadProgressParser();
        List<String> command = List.of(
                "yt-dlp", "--newline", "-x", "--audio-format", "mp3", "--audio-quality", "0",
                "-o", outputDir.resolve("%(title)s.%(ext)s").toString(),
                url);
        List<String> logs = new ArrayList<>();
        int exitCode = externalProcessExecutor.execute(command, line -> {logs.add(line); parser.parseLine(line, onProgress);});
        if (exitCode != 0) {
            String details = logs.isEmpty() ? "Sem detalhes" : logs.get(logs.size() - 1);
            throw new RuntimeException("Falha no download do áudio. Código de saída: " + exitCode + " - " + details);
        }
    }

    public void validateFolder(Path outputDir) throws IOException {
        if (Files.notExists(outputDir)) {
            Files.createDirectories(outputDir);
        }
    }

    public VideoMetadata fetchMetadata(String url) throws IOException, InterruptedException {
        List<String> command = List.of("yt-dlp", "--dump-json", "--no-playlist", url);
        String[] jsonLine = new String[1];

        int exitCode = externalProcessExecutor.execute(command, line -> {
            if (line.trim().startsWith("{")) {
                jsonLine[0] = line;
            }
        });
        if (exitCode != 0 || jsonLine[0] == null) {
            throw new RuntimeException("Não foi possível obter os metadados do vídeo.");
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(jsonLine[0]);

        String title = root.path("title").asString("Vídeo sem título");
        String thumbnail = root.path("thumbnail").asString("");
        String duration = root.path("duration_string").asString("--:--");

        return new VideoMetadata(title, thumbnail, duration);
    }
}
