# Starsector_Mod_-_Corrupted_AI_Core_Start
A custom scenario for Nexrelin where you start as an corrupted AI core.


## Status

Version 0.6.0 changes the Corrupted Nexuses: they need a corrupted beta or alpha core, there is only one per planet, abandoned stations can be converted by docking, and guard fleets are weaker at first. Colonies refuse to trade with you, with the transponder on or off. It has not been run in the game yet. See [Planning/Nexus-changes-tests.md](Planning/Nexus-changes-tests.md).

Conquest passed its tests in 0.5.0: a captured colony is destroyed and its orbital station is left abandoned. See [Planning/Conquest-tests.md](Planning/Conquest-tests.md).

Corrupted Nexuses and the ten-skill trees passed their tests in 0.4.0, see [Planning/Nexus-tests.md](Planning/Nexus-tests.md).

Core progression and the fleet rules passed their tests in 0.3.0, see [Planning/Progression-tests.md](Planning/Progression-tests.md). The start passed in 0.2.0, see [Planning/Start-tests.md](Planning/Start-tests.md).

The numbers for levels, points, skills and Nexuses are in `data/config/settings.json`.

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedcore.jar`. It needs JDK 17 or newer.
