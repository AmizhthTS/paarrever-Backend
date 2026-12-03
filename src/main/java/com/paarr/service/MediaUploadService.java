
package com.paarr.service;

import org.springframework.web.multipart.MultipartFile;

import com.paarr.dto.MediaUploadResponseDTO;

public interface MediaUploadService {

    MediaUploadResponseDTO upload(MultipartFile file);
}
