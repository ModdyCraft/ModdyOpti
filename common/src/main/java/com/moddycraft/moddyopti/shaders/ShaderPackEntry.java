package com.moddycraft.moddyopti.shaders;

import java.nio.file.Path;

/**
 * Represents a discovered shader pack (.zip archive or directory) in shaderpacks/.
 */
public record ShaderPackEntry(String name, Path path, boolean isZip) {
}
