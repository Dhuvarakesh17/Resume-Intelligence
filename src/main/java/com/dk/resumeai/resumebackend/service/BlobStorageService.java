package com.dk.resumeai.resumebackend.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import com.azure.storage.blob.sas.BlobSasPermission;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

@Service
public class BlobStorageService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024; // 5 MB

    private final BlobContainerClient blobContainerClient;

    public BlobStorageService(BlobContainerClient blobContainerClient) {
        this.blobContainerClient = blobContainerClient;
    }

    public String uploadResume(MultipartFile file, Long userId) throws IOException {
        String extension = resolveExtension(file);
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume." + extension;
        String blobName = "user-" + userId + "/resume-" + UUID.randomUUID() + "." + extension;
        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);

        String mimeType = resolveMimeType(extension);
        BlobHttpHeaders headers = new BlobHttpHeaders()
                .setContentType(mimeType)
                .setContentDisposition("inline; filename=\"" + sanitizeFilename(originalName) + "\"");

        BlobParallelUploadOptions options = new BlobParallelUploadOptions(file.getInputStream())
                .setHeaders(headers);
        blobClient.uploadWithResponse(options, null, null);

        return generateSasUrl(blobClient, mimeType, originalName);
    }

    private static String resolveExtension(MultipartFile file) {
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            String ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
            if (!ext.isBlank()) {
                return ext;
            }
        }
        // Fall back to content-type sniffing
        String contentType = file.getContentType();
        if (contentType != null) {
            if (contentType.contains("pdf")) return "pdf";
            if (contentType.contains("wordprocessingml") || contentType.contains("msword")) return "docx";
        }
        return "pdf";
    }

    public String uploadAvatar(MultipartFile file, Long userId) throws IOException {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Invalid file type. Allowed: JPEG, PNG, WEBP, GIF");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new IllegalArgumentException("Avatar file must be under 5 MB");
        }

        String extension = contentType.split("/")[1]; // e.g. "jpeg", "png"
        String fileName = "avatars/user-" + userId + "/avatar-" + UUID.randomUUID() + "." + extension;

        BlobHttpHeaders headers = new BlobHttpHeaders().setContentType(contentType);
        BlobClient blobClient = blobContainerClient.getBlobClient(fileName);
        BlobParallelUploadOptions options = new BlobParallelUploadOptions(file.getInputStream())
                .setHeaders(headers);
        blobClient.uploadWithResponse(options, null, null);

        return generateSasUrl(blobClient, contentType, null);
    }

    private String generateSasUrl(BlobClient blobClient, String mimeType, String originalName) {
        BlobSasPermission permission = new BlobSasPermission().setReadPermission(true);
        BlobServiceSasSignatureValues sasValues = new BlobServiceSasSignatureValues(
                OffsetDateTime.now().plusYears(1), permission
        );
        // Override response headers in the SAS token so Azure serves them correctly
        // regardless of what is stored on the blob itself.
        // rsct = response Content-Type, rscd = response Content-Disposition
        if (mimeType != null) {
            sasValues.setContentType(mimeType);
        }
        if (originalName != null) {
            sasValues.setContentDisposition("inline; filename=\"" + sanitizeFilename(originalName) + "\"");
        }

        String sasToken = blobClient.generateSas(sasValues);
        return blobClient.getBlobUrl() + "?" + sasToken;
    }

    private static String resolveMimeType(String extension) {
        return switch (extension.toLowerCase()) {
            case "pdf"  -> "application/pdf";
            case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "doc"  -> "application/msword";
            default     -> "application/octet-stream";
        };
    }

    /** Strips characters that are unsafe in Content-Disposition filename values. */
    private static String sanitizeFilename(String name) {
        return name.replaceAll("[\"\\\\]", "_");
    }
}
