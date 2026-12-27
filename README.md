# Starsector_Mod_-_Corrupted_AI_Core_Start
A custom scenario for Nexrelin where you start as an corrupted AI core.


## Status

Version 0.7.0 adds the threats: Omega hunts the player with Remnant fleets, human factions attack Corrupted Nexuses, and defeating an Omega ship opens the gates. A Nexus with a beta core is now a damaged station. None of this has been run in the game yet. See [Planning/Threats-tests.md](Planning/Threats-tests.md).

The changes to building Nexuses, guard fleets and docking passed their tests in 0.6.0, see [Planning/Nexus-changes-tests.md](Planning/Nexus-changes-tests.md).

Conquest passed its tests in 0.5.0: a captured colony is destroyed and its orbital station is left abandoned. See [Planning/Conquest-tests.md](Planning/Conquest-tests.md).

Corrupted Nexuses and the ten-skill trees passed their tests in 0.4.0, see [Planning/Nexus-tests.md](Planning/Nexus-tests.md).

Core progression and the fleet rules passed their tests in 0.3.0, see [Planning/Progression-tests.md](Planning/Progression-tests.md). The start passed in 0.2.0, see [Planning/Start-tests.md](Planning/Start-tests.md).

The numbers for levels, points, skills, Nexuses and threats are in `data/config/settings.json`.

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedcore.jar`. It needs JDK 17 or newer.
