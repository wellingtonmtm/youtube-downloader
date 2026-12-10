package com.github.wellingtonmtm.youtubedownloader.util;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DownloadProgressParser {
    public static final Pattern progress = Pattern.compile("\\[download\\]\\s+(\\d+\\.\\d+)%");

    public void parseLine(String line, Consumer<Double> onProgress) {
        Matcher progressMatcher = progress.matcher(line);
        if (progressMatcher.find()) {
            double converted = Double.parseDouble(progressMatcher.group(1));
            if (onProgress != null) {
                onProgress.accept(converted);
            }
        }
    }
}
