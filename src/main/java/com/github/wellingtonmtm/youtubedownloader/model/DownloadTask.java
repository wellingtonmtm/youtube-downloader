package com.github.wellingtonmtm.youtubedownloader.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class DownloadTask {
    private final String id;
    private final String url;
    private final MediaFormat format;
    private final Path outputDir;

    private volatile TaskStatus status;
    private volatile double progress;
    private volatile String errorMessage;

    @JsonIgnore
    private volatile Path filePath;

    @JsonIgnore
    private volatile Instant finishedAt;

    private volatile String title;
    private volatile String thumbnailUrl;
    private volatile String duration;
    private volatile String fileSize;

    private final VideoQuality quality;

    public DownloadTask (String url, MediaFormat format, Path outputDir, VideoQuality quality) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.status = TaskStatus.PENDENTE;
        this.url = url;
        this.format = format;
        this.outputDir = outputDir;
        this.quality = quality;
    }
}
