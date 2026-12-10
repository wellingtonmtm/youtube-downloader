package com.github.wellingtonmtm.youtubedownloader.service;

import com.github.wellingtonmtm.youtubedownloader.dto.VideoMetadata;
import com.github.wellingtonmtm.youtubedownloader.model.DownloadTask;
import com.github.wellingtonmtm.youtubedownloader.model.TaskStatus;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.function.Consumer;

@Service
public class DownloadManager {
    private final MediaService mediaService;

    public DownloadManager(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    private final ExecutorService executorService = Executors.newFixedThreadPool(3);
    private final Map<String, DownloadTask> tasks = new ConcurrentHashMap<>();

    @Value("${app.download.dir}") private Path baseDir;

    public CompletableFuture<Void> submit(DownloadTask task, Consumer<DownloadTask> onUpdate) {
        tasks.put(task.getId(), task);
       return CompletableFuture.runAsync(() -> {
            task.setStatus(TaskStatus.PROCESSANDO);
            if (onUpdate != null) onUpdate.accept(task);
            try {
                VideoMetadata meta = mediaService.fetchMetadata(task.getUrl());
                task.setTitle(meta.title());
                task.setThumbnailUrl(meta.thumbnailUrl());
                task.setDuration(meta.duration());
                if(onUpdate != null) onUpdate.accept(task);
                Path taskDir = task.getOutputDir().resolve(task.getId());
                switch (task.getFormat()) {
                    case MP3:
                        mediaService.downloadToMp3(task.getUrl(), taskDir,
                                p -> {task.setProgress(p); if(onUpdate != null) onUpdate.accept(task);});
                        if (onUpdate != null) onUpdate.accept(task);
                        break;
                    case MP4:
                        mediaService.downloadToMp4(task.getUrl(), taskDir, task.getQuality(),
                                p -> {task.setProgress(p); if(onUpdate !=null) onUpdate.accept(task);});
                        if (onUpdate != null) onUpdate.accept(task);
                        break;
                }
                try (var files = Files.list(taskDir)) {
                    Path generatedFile = files.findFirst().orElseThrow(() -> new RuntimeException("Arquivo final não encontrado"));
                    task.setFilePath(generatedFile);
                    long bytes = Files.size(generatedFile);
                    double megabytes = bytes / (1024.0 * 1024.0);
                    task.setFileSize(String.format("%.2f MB",megabytes));
                }

                task.setProgress(100.0);
                task.setStatus(TaskStatus.CONCLUIDO);
                task.setFinishedAt(Instant.now());
                if (onUpdate != null) onUpdate.accept(task);
            } catch (Exception e) {
                task.setStatus(TaskStatus.ERRO);
                task.setFinishedAt(Instant.now());
                task.setErrorMessage(e.getMessage());
                if (onUpdate != null) onUpdate.accept(task);
            }
        }, executorService);
    }

    public Optional<DownloadTask> getTask(String id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void cleanExpiredTasks() {
        Instant limite = Instant.now().minus(Duration.ofMinutes(15));

        tasks.values().removeIf(task -> {
           boolean finalizado = task.getStatus() == TaskStatus.CONCLUIDO || task.getStatus() == TaskStatus.ERRO;
           if (finalizado && task.getFinishedAt() != null && task.getFinishedAt().isBefore(limite)) {
               Path taskDir = task.getOutputDir().resolve(task.getId());
               try {
                   FileSystemUtils.deleteRecursively(taskDir);
                   return true;
               } catch (IOException e) {
                   System.err.println("Erro ao limpar pasta temporária " + taskDir + ": " + e.getMessage());
               }
           }
           return false;
        });
    }

    @PostConstruct
    public void cleanOrphanedFileOnStartup() {
        try {
            if (Files.exists(baseDir)) {
                FileSystemUtils.deleteRecursively(baseDir);
            }
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            System.err.println("Erro ao limpar diretório temporário na inicialização");
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
    }
}
