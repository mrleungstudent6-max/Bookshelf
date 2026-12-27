Bookshelf [![](http://cf.way2muchnoise.eu/228525.svg)](https://minecraft.curseforge.com/projects/bookshelf) [![](http://cf.way2muchnoise.eu/versions/228525.svg)](https://minecraft.curseforge.com/projects/bookshelf)
=========
Bookshelf is a mod that expands upon Forge and Minecraft by adding new utilities, hooks and events which are publicly available to mod authors. 

[![Nodecraft](https://nodecraft.com/assets/images/logo-dark.png)](https://nodecraft.com/r/darkhax)
This project is sponsored by Nodecraft. Use code [Darkhax](https://nodecraft.com/r/darkhax) for 30% off your first month of service!

This branch is the Forge version for Minecraft 1.15.1. It is based on the 1.15.2 version. The global loot modifiers are not included, because Forge does not have them in this version.

Compilation
===========
Gradle has to run on Java 17 to build this branch. It is easy to build Bookshelf from the repository by using Forge Gradle. Bookshelf makes use of the Forge Gradle Wrapper, which is included as part of the repository. To compile the mod, simply clone or download the repository and run the 'gradlew build' command from the command line, from within the project directory. An obfuscated jar and a dev jar will be generated in the build/libs folder. 

Dependency Management
=====================

If you are using [Gradle](https://gradle.org) to manage your dependencies, add the following into your `build.gradle` file. Make sure to replace the version with the correct one. All versions can be viewed [here](https://maven.mcmoddev.com/net/darkhax/bookshelf/Bookshelf-1.12.2/).
```
repositories {

    maven { url 'https://maven.mcmoddev.com' }
}

dependencies {

    compile "net.darkhax.bookshelf:Bookshelf:PUT_VERSION_HERE"
}
```

## New commands
These commands are not in the original version of Bookshelf.

- `/bookshelf doctor` lists the mods that use Bookshelf and checks if they accept the installed version.
- `/bookshelf loot <table>` lists the items of a loot table and the chance of getting them. It needs permission level 2.
- `/bookshelf hand GIVE`, `RECIPE` and `LOOT_TABLE` turn the held item into a command, a recipe file, or a loot table file.
- Text for Traditional Chinese (Hong Kong) was added.

Credits
=======
[ChickenBones](https://twitter.com/ChickenBones2)  
[CyanideX](https://twitter.com/theCyanideX)  
[Darkhax](https://twitter.com/Darkh4x)  
[iLexiconn](https://twitter.com/iLexiconn)   
[lclc98](https://twitter.com/lclc98)  
[SanAndreasP](https://twitter.com/SanAndreasP)  
[VikeStep](https://twitter.com/VikeStep)   
[jaredlll08](https://twitter.com/jaredlll08)  
[Vazkii](https://twitter.com/Vazkii)    
[Mezz](https://twitter.com/mezz_mc)
