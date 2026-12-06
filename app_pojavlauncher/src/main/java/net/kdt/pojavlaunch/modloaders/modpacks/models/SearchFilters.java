package net.kdt.pojavlaunch.modloaders.modpacks.models;

import org.jetbrains.annotations.Nullable;

/**
 * Search filters, passed to APIs
 */
public class SearchFilters {
    public boolean isModpack;
    /** "mod", "modpack", "resourcepack" or "shader"; null = derive from isModpack */
    @Nullable public String projectType;
    public String name;
    @Nullable public String mcVersion;

}
