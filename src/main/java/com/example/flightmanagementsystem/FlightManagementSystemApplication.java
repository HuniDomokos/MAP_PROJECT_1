package com.example.flightmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;

@SpringBootApplication
public class FlightManagementSystemApplication {

    public static void main(String[] args) {
        chooseStorageMode(args);
        SpringApplication.run(FlightManagementSystemApplication.class, args);
    }

    /**
     * Shows a small window before Spring starts, so the user can pick the storage mode.
     * The choice becomes the Spring profile (file / memory / mysql), which decides
     * which repository beans are created. Nothing is asked if a profile was already
     * given (command line, environment variable or IDE run configuration).
     */
    private static void chooseStorageMode(String[] args) {
        boolean alreadyChosen = System.getProperty("spring.profiles.active") != null
                || System.getenv("SPRING_PROFILES_ACTIVE") != null
                || Arrays.stream(args).anyMatch(a -> a.startsWith("--spring.profiles.active"));
        if (alreadyChosen) {
            return;
        }

        if (GraphicsEnvironment.isHeadless()) {
            return;                                          // no screen (server): keep the default profile
        }

        String[] labels = {"File (JSON)", "Memory", "MySQL"};
        String[] profiles = {"file", "memory", "mysql"};
        int choice;
        try {
            choice = JOptionPane.showOptionDialog(
                null,
                "Where should the data be stored?\n\n"
                        + "File: JSON files, kept after a restart\n"
                        + "Memory: RAM only, lost after a restart\n"
                        + "MySQL: database (MySQL must be running)",
                "Flight Management System - storage mode",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                labels,
                labels[0]);
        } catch (java.awt.AWTError | java.awt.HeadlessException e) {
            return;                                          // window cannot be shown: keep the default profile
        }

        if (choice == JOptionPane.CLOSED_OPTION) {
            System.exit(0);                                  // window closed: do not start
        }
        // a system property survives the DevTools restart, so the question is asked only once
        System.setProperty("spring.profiles.active", profiles[choice]);
    }
}
