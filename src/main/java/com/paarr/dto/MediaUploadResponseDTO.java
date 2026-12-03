
package com.paarr.dto;

import lombok.Data;

@Data
public class MediaUploadResponseDTO {

    private String url;
    private String fileName;
    private long size;
    private String mimeType;
}
