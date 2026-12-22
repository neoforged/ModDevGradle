package net.neoforged.moddevgradle.functional;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IsolatedProjectsTest extends AbstractFunctionalTest {
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void testNeoForgeSubproject(boolean intelliJSync) throws IOException {
        writeGroovySettingsScript("""
                plugins {
                    id "net.neoforged.moddev.repositories"
                }
                rootProject.name = "root"
                include "mod"
                """);
        writeGroovyBuildScript("");
        writeProjectFile("mod/build.gradle", """
                plugins {
                    id "net.neoforged.moddev"
                }
                neoForge {
                    version = "%s"
                    runs {
                        client {
                            client()
                        }
                    }
                }
                """.formatted(DEFAULT_NEOFORGE_VERSION));

        var result = runWithIsolatedProjects(intelliJSync);

        assertThat(result.getOutput()).contains("Not enabling NeoForged repositories since they were applied at the settings level");
        if (intelliJSync) {
            assertThat(result.getOutput()).contains("Not adding IntelliJ run configurations for project ':mod'");
        }
    }

    @Test
    void testLegacyForgeSubproject() throws IOException {
        writeGroovySettingsScript("""
                plugins {
                    id "net.neoforged.moddev.legacyforge.repositories"
                }
                rootProject.name = "root"
                include "mod"
                """);
        writeGroovyBuildScript("");
        writeProjectFile("mod/build.gradle", """
                plugins {
                    id "net.neoforged.moddev.legacyforge"
                }
                legacyForge {
                    version = "1.20.1-47.3.0"
                }
                """);

        var result = runWithIsolatedProjects(false);

        assertThat(result.getOutput()).contains("Not enabling legacy repositories since they were applied at the settings level");
    }

    private BuildResult runWithIsolatedProjects(boolean intelliJSync) {
        var args = new ArrayList<>(List.of("-Dorg.gradle.unsafe.isolated-projects=true", "help", "--info"));
        if (intelliJSync) {
            args.add("-Didea.sync.active=true");
        }
        return GradleRunner.create()
                .withPluginClasspath()
                // older Gradle versions don't report all isolated projects violations
                .withGradleVersion("9.9.4")
                .withProjectDir(testProjectDir)
                .withArguments(args)
                .build();
    }
}
