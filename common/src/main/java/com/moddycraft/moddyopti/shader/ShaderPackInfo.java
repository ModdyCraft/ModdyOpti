package com.moddycraft.moddyopti.shader;

import java.nio.file.Path;

/**
 * Descriptor for a discovered shaderpack (.zip archive or directory) in shaderpacks/.
 */
public record ShaderPackInfo(String name, Path path, boolean isZip) {
}
