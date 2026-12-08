package edu.academicerp.faculty.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {
    private String photoDirectory = "uploads/faculty-photos";
    private long maxPhotoBytes = 5_242_880;

    public String getPhotoDirectory() { return photoDirectory; }
    public void setPhotoDirectory(String photoDirectory) { this.photoDirectory = photoDirectory; }
    public long getMaxPhotoBytes() { return maxPhotoBytes; }
    public void setMaxPhotoBytes(long maxPhotoBytes) { this.maxPhotoBytes = maxPhotoBytes; }
}
