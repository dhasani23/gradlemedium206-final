package com.gradlemedium206.notification.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;

/**
 * Configuration class for Firebase Admin SDK initialization.
 */
@Configuration
public class FirebaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);

    @Value("${firebase.config.path:/firebase-service-account.json}")
    private String firebaseConfigPath;

    @Value("${firebase.database.url:https://gradlemedium206-default-rtdb.firebaseio.com}")
    private String firebaseDatabaseUrl;

    /**
     * Initializes Firebase Admin SDK with service account credentials.
     */
    @PostConstruct
    public void initializeFirebaseApp() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                ClassPathResource resource = new ClassPathResource(firebaseConfigPath);
                
                // For development environments, use a default configuration if file doesn't exist
                InputStream serviceAccount;
                if (!resource.exists()) {
                    logger.warn("Firebase configuration file not found at {}. Using default configuration.", firebaseConfigPath);
                    FirebaseOptions options = FirebaseOptions.builder()
                            .setDatabaseUrl(firebaseDatabaseUrl)
                            .build();
                    FirebaseApp.initializeApp(options);
                } else {
                    serviceAccount = resource.getInputStream();
                    FirebaseOptions options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .setDatabaseUrl(firebaseDatabaseUrl)
                            .build();
                    FirebaseApp.initializeApp(options);
                    logger.info("Firebase application has been initialized");
                }
            }
        } catch (IOException e) {
            logger.error("Error initializing Firebase", e);
        }
    }
}