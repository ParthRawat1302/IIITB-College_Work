package edu.academicerp.faculty.service;

import edu.academicerp.faculty.config.StorageProperties;
import edu.academicerp.faculty.exception.NotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class PhotoStorageService {
    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> MIME_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final Path root;
    private final long maxBytes;

    public PhotoStorageService(StorageProperties properties) {
        this.root = Path.of(properties.getPhotoDirectory()).toAbsolutePath().normalize();
        this.maxBytes = properties.getMaxPhotoBytes();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Please select an image file.");
        if (file.getSize() > maxBytes) throw new IllegalArgumentException("The image must be 5 MB or smaller.");
        String extension = extensionOf(file.getOriginalFilename());
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!EXTENSIONS.contains(extension) || !MIME_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only JPG, PNG, and WEBP images are allowed.");
        }
        String storedName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(root);
            Files.copy(file.getInputStream(), root.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
            return storedName;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to store the photograph.", exception);
        }
    }

    public boolean isManagedPath(String storedName) {
        if (storedName == null || storedName.isBlank() || storedName.contains("/") || storedName.contains("\\")) return false;
        return root.resolve(storedName).normalize().startsWith(root) && Files.exists(root.resolve(storedName));
    }

    public Resource load(String storedName) {
        if (!isManagedPath(storedName)) throw new NotFoundException("Photograph was not found.");
        try {
            Resource resource = new UrlResource(root.resolve(storedName).toUri());
            if (!resource.exists() || !resource.isReadable()) throw new NotFoundException("Photograph was not found.");
            return resource;
        } catch (IOException exception) {
            throw new NotFoundException("Photograph was not found.");
        }
    }

    public void deleteIfReplaced(String oldPath, String newPath) {
        if (oldPath == null || oldPath.isBlank() || oldPath.equals(newPath) || !isManagedPath(oldPath)) return;
        try {
            Files.deleteIfExists(root.resolve(oldPath));
        } catch (IOException exception) {
            // The database update already succeeded. Retaining a stale local file is safer than failing the saved request.
        }
    }

    private String extensionOf(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot < 1 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
