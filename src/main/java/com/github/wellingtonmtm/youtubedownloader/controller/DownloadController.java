package com.github.wellingtonmtm.youtubedownloader.controller;

import com.github.wellingtonmtm.youtubedownloader.dto.DownloadRequest;
import com.github.wellingtonmtm.youtubedownloader.model.DownloadTask;
import com.github.wellingtonmtm.youtubedownloader.model.TaskStatus;
import com.github.wellingtonmtm.youtubedownloader.service.DownloadManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Optional;

@RestController
@RequestMapping("/api/downloads")
public class DownloadController {
    private final DownloadManager downloadManager;

    @Value("${app.download.dir}") private Path outputDir;
    public DownloadController(DownloadManager downloadManager) {
        this.downloadManager = downloadManager;
    }

    @PostMapping
    public ResponseEntity<DownloadTask> createTask(@RequestBody DownloadRequest request) {
        DownloadTask task = new DownloadTask(request.url(), request.format(), outputDir, request.quality());
        downloadManager.submit(task,null);

        return ResponseEntity.accepted().body(task);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DownloadTask> checkTask(@PathVariable String id) {
        return downloadManager.getTask(id).map(
                ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> downloadFile(@PathVariable String id) throws MalformedURLException {
        Optional<DownloadTask> taskOptional = downloadManager.getTask(id);

        if (taskOptional.isEmpty() ||taskOptional.get().getStatus() != TaskStatus.CONCLUIDO ||
                taskOptional.get().getFilePath() == null) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = taskOptional.get().getFilePath();
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(resource.getFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }
}
