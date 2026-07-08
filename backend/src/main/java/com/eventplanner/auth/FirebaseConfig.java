package com.eventplanner.auth;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import java.io.FileInputStream;
import java.io.IOException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(FirebaseProperties.class)
public class FirebaseConfig {

    @Bean
    @ConditionalOnProperty(prefix = "app.security.firebase", name = "enabled", havingValue = "true")
    FirebaseAuth firebaseAuth(FirebaseProperties properties) throws IOException {
        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseOptions.Builder builder = FirebaseOptions.builder();

            if (StringUtils.hasText(properties.serviceAccountPath())) {
                builder.setCredentials(GoogleCredentials.fromStream(new FileInputStream(properties.serviceAccountPath())));
            } else {
                builder.setCredentials(GoogleCredentials.getApplicationDefault());
            }

            if (StringUtils.hasText(properties.projectId())) {
                builder.setProjectId(properties.projectId());
            }

            FirebaseApp.initializeApp(builder.build());
        }

        return FirebaseAuth.getInstance();
    }
}
