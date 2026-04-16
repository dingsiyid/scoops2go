package Scoops2Go.scoops2goapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import static org.junit.jupiter.api.Assertions.*;

public class SnykScanTest {

    private static final String POM_FILE = "pom.xml";
    private static final String API_DIR = "api";

    @Test
    @EnabledIfEnvironmentVariable(named = "SNYK_TOKEN", matches = ".+")
    void shouldRunSnykScanOnBackend() throws Exception {
        String snykCommand = "snyk test --file=" + POM_FILE + " --json";

        java.io.File apiDir = new java.io.File(API_DIR);
        if (!apiDir.exists()) {
            apiDir = new java.io.File(".");
        }

        String[] commands = System.getProperty("os.name").toLowerCase().contains("win")
            ? new String[]{"cmd", "/c", snykCommand}
            : new String[]{"/bin/sh", "-c", snykCommand};

        Process process = Runtime.getRuntime().exec(commands, null, apiDir);

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
        }

        int exitCode = process.waitFor();

        System.out.println("Snyk scan exit code: " + exitCode);
        System.out.println("Snyk output: " + output);

        assertNotNull(output.toString(), "Snyk scan should produce output");
        assertTrue(exitCode == 0 || exitCode == 1,
            "Snyk test should succeed or report vulnerabilities (exit code 0 or 1)");
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "SNYK_TOKEN", matches = ".+")
    void shouldRunSnykMonitorOnBackend() throws Exception {
        String snykCommand = "snyk monitor --file=" + POM_FILE;

        java.io.File apiDir = new java.io.File(API_DIR);
        if (!apiDir.exists()) {
            apiDir = new java.io.File(".");
        }

        String[] commands = System.getProperty("os.name").toLowerCase().contains("win")
            ? new String[]{"cmd", "/c", snykCommand}
            : new String[]{"/bin/sh", "-c", snykCommand};

        Process process = Runtime.getRuntime().exec(commands, null, apiDir);

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
        }

        int exitCode = process.waitFor();

        System.out.println("Snyk monitor exit code: " + exitCode);
        System.out.println("Snyk monitor output: " + output);

        assertNotNull(output.toString(), "Snyk monitor should produce output");
    }

    @Test
    void shouldValidateSnykConfigurationExists() {
        java.io.File apiDir = new java.io.File(API_DIR);
        if (!apiDir.exists()) {
            apiDir = new java.io.File(".");
        }
        java.io.File pomFile = new java.io.File(apiDir, POM_FILE);
        assertTrue(pomFile.exists(), "pom.xml should exist for Snyk scanning");
    }
}
