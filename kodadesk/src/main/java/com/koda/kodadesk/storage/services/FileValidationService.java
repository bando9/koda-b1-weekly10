package com.koda.kodadesk.storage.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.tika.Tika;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodadesk.storage.config.FileStorageProperties;
import com.koda.kodadesk.storage.exceptions.AttachmentException;
import com.koda.kodadesk.storage.models.AllowedFileType;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileValidationService {
    private final FileStorageProperties properties;
    private final Tika tika;

    public AllowedFileType validatedRequest(MultipartFile file) {
        validateSize(file);

        String fileName = file.getOriginalFilename();
        validateFileName(fileName);

        String extentions = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);

        AllowedFileType type = AllowedFileType.fromExtention(extentions);
        validateDeclareContentType(file, type);

        return type;

    }

    // *Helper
    public void validateDeclareContentType(MultipartFile file, AllowedFileType type) {
        String declared = file.getContentType();

        if (declared == null || declared.equalsIgnoreCase("application/octet-stream"))
            return;

        if (!type.contentType().equalsIgnoreCase(declared))
            throw new AttachmentException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Declared content type does not match");
    }

    public void validateFileName(String fileName) {
        if (fileName == null
                || fileName.contains("..")
                || fileName.lastIndexOf(".") <= 0
                || fileName.endsWith(".")
                || fileName.endsWith(" "))
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid file name");
    }

    public void validateSize(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "File status must not be empty");
        }

        if (file.getSize() > properties.maxFileSizeBytes()) {
            throw new AttachmentException(HttpStatus.CONTENT_TOO_LARGE, "File exceeds the maximum allowed size");
        }
    }

    // *another helper
    public void validateContent(Path stagedFile, AllowedFileType expectedType) throws IOException {
        String detectedType;

        try (InputStream input = Files.newInputStream(stagedFile)) {
            detectedType = tika.detect(input);
        }

        boolean docxContainer = expectedType == AllowedFileType.DOCX
                && Set.of("application/zip", "application/x-tika-ooxml").contains(detectedType);

        if (!expectedType.contentType().equals(detectedType) && !docxContainer)
            throw new AttachmentException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Detected file type does not match");

        switch (expectedType) {

            case JPEG, PNG -> validateImage(stagedFile, expectedType);
            // case PDF -> validatePdf(stagedFile);
            case DOCX -> validateDocx(stagedFile);
        }
    }

    private void validateImage(Path file, AllowedFileType expectedType) {
        try (ImageInputStream input = ImageIO.createImageInputStream(file.toFile())) {
            if (input == null)
                throw invalidStructure();
            var readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext())
                throw invalidStructure();

            ImageReader reader = readers.next();

            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName()
                        .toLowerCase(Locale.ROOT);

                String normalizedFormat = format == null ? "" : format.toLowerCase();
                boolean matchingFormat = switch (expectedType) {
                    // case JPEG:format.equals("jpg");format.equals("jpeg");
                    case JPEG -> "jpg".equals(normalizedFormat)
                            || "jpeg".equals(normalizedFormat);
                    case PNG -> "png".equals(normalizedFormat);
                    default -> false;
                };

                if (!matchingFormat)
                    throw invalidStructure();

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                // long pixel = (long) width * height;

                if (width <= 0 || height <= 0)
                    throw new AttachmentException(HttpStatus.BAD_REQUEST, "Image dimensions exceed the allowed limit");

                var image = reader.read(0);
                image.flush();
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw invalidStructure();
        }
    }

    private void validateDocx(Path file) {
        try (
                InputStream input = Files.newInputStream(file);
                XWPFDocument document = new XWPFDocument(input)) {
            String mainContentType = document
                    .getPackagePart()
                    .getContentType();
            String expectedMainType = "application/vnd.openxmlformats-"
                    + "officedocument.wordprocessingml"
                    + ".document.main+xml";

            if (!expectedMainType.equals(mainContentType))
                throw invalidStructure();
        } catch (AttachmentException e) {
            throw e;
        } catch (IOException | RuntimeException e) {

            throw invalidStructure();
        }

    }

    private AttachmentException invalidStructure() {
        return new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid or unreadable file structure");
    }
}
