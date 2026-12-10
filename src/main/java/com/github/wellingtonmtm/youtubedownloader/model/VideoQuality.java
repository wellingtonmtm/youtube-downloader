package com.github.wellingtonmtm.youtubedownloader.model;

import lombok.Getter;

@Getter
public enum VideoQuality {
    BEST("Máxima", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"),
    P1080("1080p", "bestvideo[height<=1080][ext=mp4]+bestaudio[ext=m4a]/best[height<=1080][ext=mp4]/best"),
    P720("720p", "bestvideo[height<=720p][ext=mp4]+bestaudio[ext=m4a]/best[height<=720p][ext=mp4]/best"),
    P480("480p", "bestvideo[height<480p][ext=mp4]+bestaudio[ext=m4a]/best[height<=480p][ext=mp4]/best");

    private final String label;
    private final String formatSelector;

    VideoQuality (String label, String formatSelector) {
        this.label = label;
        this.formatSelector = formatSelector;
    }
}
