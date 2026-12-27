package net.darkhax.bookshelf.api;

/**
 * A mod that depends on another mod.
 *
 * @param name         The name of the mod.
 * @param version      The version of the mod.
 * @param versionRange The versions of the other mod that are accepted. This is empty if any version is accepted.
 * @param required     Whether the mod can not be used without the other mod.
 * @param satisfied    Whether the installed version of the other mod is accepted.
 */
public record ModDependent(String name, String version, String versionRange, boolean required, boolean satisfied) {
}
