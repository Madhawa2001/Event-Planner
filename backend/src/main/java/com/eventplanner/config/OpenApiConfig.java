package com.eventplanner.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI eventPlannerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Event Planner API")
                        .version("0.0.1")
                        .description("REST API for the Event Planner backend."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components().addSecuritySchemes(
                        BEARER_AUTH,
                        new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("Firebase/dev token")
                ))
                .addTagsItem(new Tag().name("Auth"))
                .addTagsItem(new Tag().name("Users"))
                .addTagsItem(new Tag().name("Events"))
                .addTagsItem(new Tag().name("Invitations"))
                .addTagsItem(new Tag().name("Agenda"))
                .addTagsItem(new Tag().name("Announcements"))
                .addTagsItem(new Tag().name("RSVP"))
                .addTagsItem(new Tag().name("Media"))
                .addTagsItem(new Tag().name("Photo Contests"))
                .addTagsItem(new Tag().name("Notifications"))
                .addTagsItem(new Tag().name("Check-in"))
                .addTagsItem(new Tag().name("Guest Groups"))
                .addTagsItem(new Tag().name("Polls"))
                .addTagsItem(new Tag().name("Dashboard"));
    }
}
