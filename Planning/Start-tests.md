# Playable start tests (version 0.2.0)

All six passed on 2026-12-27. Version 0.2.1 then changed two things, which still need a look:

- **Hostility:** every faction is at -75 or lower, also in an existing save after one day.
- **Total loss:** after respawning, a screen tells how a salvager towed you to port, and a small debris field surrounds you. Your transponder is off.

## Install

1. Delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, then unzip the new one there.
2. Enable it with Nexerelin, Crew Replacer, LazyLib, MagicLib and Console Commands. Leave PatchLib off.
3. Start a new game. In Nexerelin's faction screen pick the custom start option, then "Corrupted AI core".

## Tests

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Menu entry | Pick the start, press Back once, then pick it again and finish. | You get 1 Glimmer and 2 Lumens, not 6 ships. |
| 2 | Spawn and intro | Begin the game. | The intro shows once. You are next to a damaged Remnant Nexus, and your portrait is the corrupted core. |
| 3 | Ship trait | Open the refit screen on each ship. | Each has the corrupted trait and none has the automated one. You are captain of the Glimmer. |
| 4 | Escape | Leave through a jump point. | It is tense but possible. Remnants chase you and stay behind in the system. |
| 5 | Hostile factions | Look at the factions tab, then again after a month. | Everyone is hostile both times. |
| 6 | Total loss | Save first. Then let your whole fleet be destroyed. | You come back with the three droneships, not a crewed ship. |

Run `corrupted status` after test 3 and again after test 6.

An old test save should also repair itself: any corrupted ship that still has the automated hullmod loses it on load.

## Numbers to judge

- 40 work drones, 60 supplies and 120 fuel. Is that enough to reach a first salvage site?
- One hunter fleet of about 15 fleet points. Is it too easy or too hard to get away from?

## Not in this version

Consuming cores, levels, Automated Ship Points, combat readiness limits, the conversion hullmod and the real skill tree are step 3.
