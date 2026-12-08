package edu.academicerp.faculty;

import edu.academicerp.faculty.config.AppSecurityProperties;
import edu.academicerp.faculty.config.StorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({AppSecurityProperties.class, StorageProperties.class})
public class FacultyModuleApplication {
    public static void main(String[] args) {
        SpringApplication.run(FacultyModuleApplication.class, args);
    }
}
