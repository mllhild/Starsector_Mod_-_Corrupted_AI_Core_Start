# Core progression and fleet rule tests (version 0.3.0)

Start a new game for these tests. Saves from 0.2.1 and older use skills that no longer exist.

Install as before: delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, unzip the new one there, and leave PatchLib off.

## Tests

The console commands `corrupted cores` and `corrupted ships` hand out what the tests need.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Core Interface | Look at the ability bar, then press the Core Interface button. | It opens a menu with your level and your Automated Ship Points (13 of 60 at the start). |
| 2 | Consume | Run `corrupted cores`, then consume a gamma, a beta and an alpha core. | You reach level 5 with 2 points left over. You gain 4 skill points, 8 story points and 60 Automated Ship Points. |
| 3 | Skills | Open the character screen and spend the points. | There are three trees with six skills each, and tier 2 opens after 2 points. Piloted skills have an elite version for a story point. |
| 4 | Corrupted core | Corrupt a gamma core in the menu and assign it on the fleet screen. | It commands a ship, and that ship now uses 3 times as many points. |
| 5 | Over budget | Run `corrupted ships`. Corrupt an alpha core and assign it to the Radiant, then open the refit screen on any ship. | The corrupted trait shows points used, budget and maximum readiness. The Radiant alone uses 300 points, so every ship's maximum readiness drops well below 100%. Taking the core off brings it back. |
| 6 | Conversion | Look at the Hammerhead, then install Corrupted Conversion on it. | Before: 0% readiness, no crew, marked "Not Converted". After: it costs 20 ordnance points, the mark is gone and readiness climbs. |
| 7 | Recovery | Win a battle against Remnants. | You can recover some of their ships, and they join as corrupted ships. |
| 8 | Level cap | Consume the remaining cores. | Consuming stops at level 20, and leftover cores stay in your cargo. |
| 9 | Save and load | Save, load, and look at level, skills and readiness. | Nothing changed. |

Run `corrupted status` after tests 5 and 8.

## Numbers to judge

- Since 0.4.0, a ship within budget has 70% maximum readiness, like any ship in the base game. In 0.3.0 it was 100%.
- Level 20 takes 190 points. Cores are worth 1 (gamma), 3 (beta), 8 (alpha) and 25 (omega).
- All of these are in `data/config/settings.json` and can be changed without rebuilding.

## Not in this version

The Nexus Dominion tree and the change to ten skills per tree came in 0.4.0, see [Nexus-tests.md](Nexus-tests.md). Derelict drones and automated ships from other mods can't be corrupted yet.
