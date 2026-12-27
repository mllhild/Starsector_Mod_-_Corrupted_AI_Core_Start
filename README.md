# Starsector_Mod_-_Corrupted_AI_Core_Start
A custom scenario for Nexrelin where you start as an corrupted AI core.


## Status

Version 0.2.0 has the playable start: the Nexerelin menu entry, spawn, intro and starting fleet. The prototype tests passed except for a leftover hullmod, which this version fixes. See [Planning/Start-tests.md](Planning/Start-tests.md).

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedcore.jar`. It needs JDK 17 or newer.
