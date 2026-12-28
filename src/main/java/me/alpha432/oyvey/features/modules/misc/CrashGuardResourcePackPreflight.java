package me.alpha432.oyvey.features.modules.misc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Bounded resource-pack archive inspection before Minecraft reloads its assets. */
final class CrashGuardResourcePackPreflight {
    private CrashGuardResourcePackPreflight() {}

    static boolean isSafe(Path path, int maxEntries, long maxExpandedBytes) {
        if (path == null || !Files.exists(path)) return false;
        try {
            if (Files.isDirectory(path)) {
                int count = 0;
                long total = 0;
                try (var stream = Files.walk(path)) {
                    var iterator = stream.iterator();
                    while (iterator.hasNext()) {
                        Path entry = iterator.next();
                        if (Files.isSymbolicLink(entry)) return false;
                        if (!Files.isRegularFile(entry)) continue;
                        if (++count > maxEntries) return false;
                        long size = Files.size(entry);
                        if (size < 0 || size > maxExpandedBytes - total) return false;
                        total += size;
                    }
                }
                return true;
            }
            if (Files.size(path) > maxExpandedBytes) return false;
            try (ZipFile zip = new ZipFile(path.toFile())) {
                Enumeration<? extends ZipEntry> entries = zip.entries();
                Set<String> names = new HashSet<>();
                int count = 0;
                long expanded = 0;
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (++count > maxEntries) return false;
                    String name = entry.getName();
                    if (name == null || name.isBlank() || name.indexOf('\0') >= 0) return false;
                    String normalized = name.replace('\\', '/');
                    if (normalized.startsWith("/") || normalized.matches("^[A-Za-z]:.*")) return false;
                    for (String part : normalized.split("/")) if (part.equals("..")) return false;
                    if (!names.add(normalized.toLowerCase(Locale.ROOT))) return false;
                    long size = Math.max(0L, entry.getSize());
                    long compressed = Math.max(0L, entry.getCompressedSize());
                    if (size > maxExpandedBytes - expanded) return false;
                    expanded += size;
                    if (compressed > 0 && size / compressed > 200L) return false;
                    if (!entry.isDirectory() && size > 64L * 1024L * 1024L) return false;
                }
            }
            return true;
        } catch (IOException | RuntimeException exception) {
            return false;
        }
    }
}
