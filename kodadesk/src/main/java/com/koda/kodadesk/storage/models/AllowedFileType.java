package com.koda.kodadesk.storage.models;

import java.util.Arrays;
import java.util.Set;

import org.springframework.http.HttpStatus;

import com.koda.kodadesk.storage.exceptions.AttachmentException;

public enum AllowedFileType {
    JPEG(
            Set.of("jpg", "jpeg"), "image/jpeg"),
    PNG(Set.of("png"), "image/png"),
    DOCX(Set.of("docs"), "application/vnd.openxmlformats-officedocument" + ".wordprocessingml.document");

    private final Set<String> extentions;
    private final String contentType;

    AllowedFileType(Set<String> extentions, String contentType) {
        this.extentions = extentions;
        this.contentType = contentType;
    }

    public String contentType() {
        return contentType;
    }

    public static AllowedFileType fromExtention(String extention) {
        return Arrays.stream(values())
                .filter(type -> type.extentions.contains(extention))
                .findFirst()
                .orElseThrow(() -> new AttachmentException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "File extention is not allowed"));
    }
}
