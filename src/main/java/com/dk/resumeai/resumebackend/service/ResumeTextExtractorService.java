package com.dk.resumeai.resumebackend.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Locale;

@Service
public class ResumeTextExtractorService {

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return tika.parseToString(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract text from resume", e);
        }
    }

    /**
     * Heuristic format score (0-100) based on parseability + structural cues.
     * Returns null when there is no usable document artifact (plain text fallback path).
     */
    public Double calculateFormatScore(MultipartFile file, String extractedText) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalName = file.getOriginalFilename();
        String extension = resolveExtension(originalName);
        if ("txt".equals(extension)) {
            return null;
        }

        double score = 50.0;

        if ("pdf".equals(extension) || "doc".equals(extension) || "docx".equals(extension)) {
            score += 10.0;
        }

        if (extractedText != null && !extractedText.isBlank()) {
            score += 15.0;

            String lower = extractedText.toLowerCase(Locale.ROOT);
            if (lower.contains("experience") || lower.contains("education") || lower.contains("skills")) {
                score += 8.0;
            }

            int bulletCount = countOccurrences(extractedText, "- ")
                    + countOccurrences(extractedText, "* ")
                    + countOccurrences(extractedText, "\u2022");
            if (bulletCount >= 3) {
                score += 6.0;
            }

            int lineCount = extractedText.split("\\R").length;
            if (lineCount >= 12) {
                score += 4.0;
            }

            if (hasTabularSignal(extractedText)) {
                score += 7.0;
            }
        }

        return Math.max(0.0, Math.min(100.0, score));
    }

    private String resolveExtension(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private int countOccurrences(String value, String token) {
        int count = 0;
        int index = 0;
        while ((index = value.indexOf(token, index)) >= 0) {
            count++;
            index += token.length();
        }
        return count;
    }

    private boolean hasTabularSignal(String text) {
        int pipeCount = countOccurrences(text, "|");
        int tabCount = countOccurrences(text, "\t");
        return pipeCount >= 4 || tabCount >= 2;
    }
}
