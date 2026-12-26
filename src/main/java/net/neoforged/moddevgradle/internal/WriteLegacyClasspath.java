package net.neoforged.moddevgradle.internal;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.TreeSet;
import javax.inject.Inject;
import net.neoforged.moddevgradle.internal.utils.FileUtils;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;

abstract class WriteLegacyClasspath extends DefaultTask {
    @Inject
    public WriteLegacyClasspath() {}

    @Input
    abstract ListProperty<String> getEntries();

    void addEntries(Object... filesNotation) {
        var files = getProject().files(filesNotation);
        getEntries().addAll(getProject().provider(() -> {
            // Use a provider indirection to remove task dependencies.
            // Use file names only.
            return files.getFiles().stream()
                    // Some dependencies (such as Graal JS) can have non-jar artifacts.
                    // Leaving them on the legacy CP will crash when SJH fails to open a filesystem for them,
                    // so we ignore them since they would be ignored on the normal java classpath.
                    .filter(file -> file.isDirectory() || file.getName().endsWith(".jar") || file.getName().endsWith(".zip"))
                    .map(WriteLegacyClasspath::canonicalPath)
                    .toList();
        }));
    }

    // Resolve symlinks so legacy classpath paths match the canonical paths exposed by the class loader.
    private static String canonicalPath(File file) {
        try {
            return file.toPath().toRealPath().toString();
        } catch (IOException e) {
            return file.getAbsolutePath();
        }
    }

    @OutputFile
    abstract RegularFileProperty getLegacyClasspathFile();

    @TaskAction
    public void writeLegacyClasspath() throws IOException {
        var legacyClasspath = new StringBuilder();
        // Copy the entries to a tree set to ensure deterministic order if we have to debug classpath problems...
        for (var entry : new TreeSet<>(getEntries().get())) {
            legacyClasspath.append(entry).append(System.lineSeparator());
        }

        var destination = getLegacyClasspathFile().getAsFile().get().toPath();
        // BootStrapLauncher reads this file using UTF-8
        FileUtils.writeStringSafe(destination, legacyClasspath.toString(), StandardCharsets.UTF_8);
    }
}
