package com.ClubCycle.ClubCycle.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.sql.DataSource;
import java.sql.Connection;

@RestController
public class HomeController {

    @Autowired
    private DataSource dataSource;

    @SuppressWarnings("unchecked")
    @GetMapping("/")
    public ResponseEntity<String> healthCheck() {
        try {
            Connection connection = dataSource.getConnection();
            if (connection != null && !connection.isClosed()) {
                connection.close();
                return ResponseEntity.ok("Welcome to ClubCycle! Database connection: OK");
            }
            return (ResponseEntity<String>) ResponseEntity.internalServerError();
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Welcome to ClubCycle! Database connection: FAILED");
        }
    }
}
