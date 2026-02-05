package com.example.Club_Cycle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing
public class MongoAuditingConfig {
    // This configuration automatically populates @CreatedDate and @LastModifiedDate
}
