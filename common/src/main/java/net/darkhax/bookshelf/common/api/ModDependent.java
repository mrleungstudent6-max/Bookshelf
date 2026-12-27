package net.darkhax.bookshelf.common.api;

/**
 * Describes a mod that depends on another mod.
 *
 * @param mod          The mod that has the dependency.
 * @param versionRange The versions that it accepts, in the format used by the platform. This is empty when any version
 *                     is accepted.
 * @param required     If the mod can not load without the dependency.
 * @param satisfied    If the version that is currently loaded is accepted.
 */
public record ModDependent(ModEntry mod, String versionRange, boolean required, boolean satisfied) {
}
