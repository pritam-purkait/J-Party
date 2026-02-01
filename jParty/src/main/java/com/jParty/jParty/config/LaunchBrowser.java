package com.jParty.jParty.config;


import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.net.URI;

@Component
public class LaunchBrowser implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI("http://localhost:8080/admin"));
            } else {
                System.out.println("⚠️ Desktop browse not supported on this system.");
            }
            System.out.println("Headless: " + java.awt.GraphicsEnvironment.isHeadless());
            System.out.println("Desktop supported: " + java.awt.Desktop.isDesktopSupported());

        } catch (Exception e) {
            System.out.println("❌ Failed to open browser: " + e.getMessage());
        }
    }
}
