# Starsector_Mod_-_Corrupted_AI_Core_Start
A custom scenario for Nexrelin where you start as an corrupted AI core.


## Status

Version 0.3.0 adds core progression and the fleet rules: consuming AI cores, 20 levels, Automated Ship Points, the conversion hullmod and three skill trees. It has not been run in the game yet. See [Planning/Progression-tests.md](Planning/Progression-tests.md). The start itself passed its tests in 0.2.0, see [Planning/Start-tests.md](Planning/Start-tests.md).

The numbers for levels, points and drone skills are in `data/config/settings.json`.

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedcore.jar`. It needs JDK 17 or newer.
