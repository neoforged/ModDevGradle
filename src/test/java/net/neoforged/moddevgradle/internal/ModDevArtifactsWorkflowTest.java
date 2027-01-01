package net.neoforged.moddevgradle.internal;

import static org.assertj.core.api.Assertions.assertThat;

import net.neoforged.moddevgradle.internal.utils.VersionCapabilitiesInternal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class ModDevArtifactsWorkflowTest {
    @ParameterizedTest
    @CsvSource({
            "1.20.1,21", // Minecraft uses Java 17, but NFRT needs at least Java 21
            "1.21.11,21",
            "26.1,25",
            "26.4.1,25",
    })
    void testNfrtJavaVersion(String minecraftVersion, int expectedJavaVersion) {
        var capabilities = VersionCapabilitiesInternal.ofMinecraftVersion(minecraftVersion);
        assertThat(ModDevArtifactsWorkflow.getNfrtJavaVersion(capabilities)).isEqualTo(expectedJavaVersion);
    }
}
