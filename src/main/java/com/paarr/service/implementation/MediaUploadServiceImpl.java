
package com.paarr.service.implementation;

import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.paarr.dto.MediaUploadResponseDTO;
import com.paarr.service.MediaUploadService;
import com.paarr.util.AWSUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MediaUploadServiceImpl implements MediaUploadService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;


    @Autowired
    private AWSUtil awsUtil;

    @Override
    public MediaUploadResponseDTO upload(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("File size must not exceed 10 MB");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || !originalFileName.contains(".")) {
            throw new RuntimeException("Invalid file name");
        }

        String extension = originalFileName.substring(
                originalFileName.lastIndexOf(".") + 1).toLowerCase(Locale.ROOT);

        String mimeType = getMimeType(extension);

        if (mimeType == null) {
            throw new RuntimeException("Only JPG, JPEG, PNG, WEBP and PDF files are allowed");
        }

        String contentType = file.getContentType();

        if (contentType != null
                && !contentType.equalsIgnoreCase(mimeType)
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new RuntimeException("File content type does not match its extension");
        }

        String fileName = "media_" + UUID.randomUUID();

        String uploadedFile;

        try {
            uploadedFile = awsUtil.saveFile(
                    file.getInputStream(),
                    fileName,
                    extension,
                    "category"
            );
        } catch (Exception e) {
            log.error("Media upload failed", e);
            throw new RuntimeException("File upload failed");
        }

        if (uploadedFile == null || uploadedFile.isEmpty()) {
            throw new RuntimeException("File upload failed");
        }

        String imageUrl = awsUtil.getpreSignedFile(
                5, uploadedFile, "category");

        if (imageUrl == null || imageUrl.isEmpty()) {
            throw new RuntimeException("Unable to generate uploaded file URL");
        }

        MediaUploadResponseDTO response = new MediaUploadResponseDTO();

        response.setUrl(imageUrl);
        response.setFileName(fileName + "." + extension);
        response.setSize(file.getSize());
        response.setMimeType(mimeType);

        return response;
    }

    private String getMimeType(String extension) {

        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";

            case "png":
                return "image/png";

            case "webp":
                return "image/webp";

            case "pdf":
                return "application/pdf";

            default:
                return null;
        }
    }
}
