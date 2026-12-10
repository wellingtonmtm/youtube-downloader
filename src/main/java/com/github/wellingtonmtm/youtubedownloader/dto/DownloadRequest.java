package com.github.wellingtonmtm.youtubedownloader.dto;

import com.github.wellingtonmtm.youtubedownloader.model.MediaFormat;
import com.github.wellingtonmtm.youtubedownloader.model.VideoQuality;

import java.net.URI;

public record DownloadRequest(String url, MediaFormat format, VideoQuality quality) {
    public DownloadRequest {
        if (url == null || url.isBlank() || format == null) {
            throw new IllegalArgumentException("URL e formato são obrigatórios");
        }
        url = url.trim();

        if (quality == null) {
            quality = VideoQuality.BEST;
        }

        if (url.startsWith("[") && url.contains("](") && url.endsWith(")")) {
            int inicio = url.indexOf("](") + 2;
            int fim = url.lastIndexOf(")");
            url = url.substring(inicio, fim);
        }
        URI uri;
        try {
            uri = URI.create(url);
            boolean protocoloValido = "http".equalsIgnoreCase(uri.getScheme()) ||
                    "https".equalsIgnoreCase(uri.getScheme());
            if (!protocoloValido || uri.getHost() == null ) {
                throw new IllegalArgumentException("URL inválida: informe um novo link http ou https válido");
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("URL inválida: informe um novo link http ou https válido");
        }
    }
}
