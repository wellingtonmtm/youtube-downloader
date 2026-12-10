package com.github.wellingtonmtm.youtubedownloader.util;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProgressParser {
    private double totalDurationSeconds = 0;

    private static final Pattern duration = Pattern.compile("Duration:\\s(\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");
    private static final Pattern progress = Pattern.compile("time=(\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");


    public void parseLine(String line, Consumer<Double> onProgress) {
        if (totalDurationSeconds == 0) {
            Matcher durationMatcher = duration.matcher(line);
            if (durationMatcher.find()) {
                totalDurationSeconds = parseSeconds(durationMatcher);
            }
        } else if (totalDurationSeconds > 0) {
            Matcher progressMatcher = progress.matcher(line);
            if (progressMatcher.find()) {
                double currentSeconds = parseSeconds(progressMatcher);
                double resultado = (currentSeconds / totalDurationSeconds) * 100.0;
                resultado = Math.min(100.0, resultado);
                if (onProgress != null) {
                    onProgress.accept(resultado);
                }
            }
        }
    }

    private double parseSeconds(Matcher matcher) {
        int horas = Integer.parseInt(matcher.group(1));
        int minutos = Integer.parseInt(matcher.group(2));
        double segundos = Double.parseDouble(matcher.group(3));
        return horas * 3600 + minutos * 60 + segundos;
    }
}
