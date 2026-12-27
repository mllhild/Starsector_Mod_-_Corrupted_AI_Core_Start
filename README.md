# Starsector_Mod_-_Corrupted_AI_Core_Start
A custom scenario for Nexrelin where you start as an corrupted AI core.


## Status

Version 0.4.0 adds the Corrupted Nexus: three ways to get one, storage, refits, ship production, monthly goods and income, and guard fleets. Every skill tree now has ten skills. It has not been run in the game yet. See [Planning/Nexus-tests.md](Planning/Nexus-tests.md).

Core progression and the fleet rules passed their tests in 0.3.0, see [Planning/Progression-tests.md](Planning/Progression-tests.md). The start passed in 0.2.0, see [Planning/Start-tests.md](Planning/Start-tests.md).

The numbers for levels, points, skills and Nexuses are in `data/config/settings.json`.

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedcore.jar`. It needs JDK 17 or newer.
