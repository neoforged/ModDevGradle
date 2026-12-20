package net.neoforged.moddevgradle.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WriteLegacyClasspathTest {
    @Test
    void canonicalizesSymlinkedEntries(@TempDir Path tempDir) throws IOException {
        Path realDir = Files.createDirectory(tempDir.resolve("real"));
        Path linkDir = tempDir.resolve("link");
        try {
            Files.createSymbolicLink(linkDir, realDir);
        } catch (IOException | UnsupportedOperationException e) {
            Assumptions.abort("Symbolic links are not supported: " + e);
        }
        Path realJar = Files.write(realDir.resolve("demo.jar"), new byte[] { 1 });
        Path linkJar = linkDir.resolve("demo.jar");

        var project = ProjectBuilder.builder().withProjectDir(tempDir.toFile()).build();
        var task = project.getTasks().register("writeLegacyClasspath", WriteLegacyClasspath.class).get();
        Path outputFile = tempDir.resolve("legacyClasspath.txt");
        task.getLegacyClasspathFile().set(outputFile.toFile());
        task.addEntries(linkJar.toFile());
        task.writeLegacyClasspath();

        assertThat(Files.readString(outputFile, StandardCharsets.UTF_8).trim())
                .isEqualTo(realJar.toRealPath().toString());
    }
}
