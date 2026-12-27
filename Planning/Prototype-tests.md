# Prototype tests (version 0.1.1)

Done on 2026-12-27: tests 2 to 5 passed. In test 1 the ship kept the old automated hullmod and refused a captain. Version 0.2.0 fixes that. For the current tests see [Start-tests.md](Start-tests.md).

Use a throwaway save. Once the mod is in a save, that save needs it to load.

## Install

1. Unzip the mod into `Starsector/mods`.
2. Enable it with Crew Replacer, LazyLib and Console Commands. Leave PatchLib off.
3. Load a save with your fleet inside a star system, open the console and run `corrupted setup`.

This adds three corrupted ships, three AI cores, 40 work drones, 100 marine drones and 4 skill points.

## Tests

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Fly a corrupted ship | On the fleet screen, make the Corrupted Brilliant your flagship. Run `corrupted remnants` and fight. | You fly it yourself. The ship shows 0 crew. |
| 2 | Core officers | Run `corrupted core alpha`. Assign the new officer to a corrupted ship, then swap it to another. Try a human officer on a corrupted ship too. | The core commands the ship and can be moved. The human is removed with a message. |
| 3 | Drone salvage | Run `corrupted salvage`. Salvage the station and the debris field. | Your drones count as crew and heavy machinery in the recovery estimate. |
| 4 | Drone raid | Raid any hostile colony. | The raid screen counts your 100 marine drones, and losses come out of them. |
| 5 | Skill trees | Open the character screen and spend the points. | Only the Corruption tree is there, with 4 placeholder skills. |

While testing, also check:

- **XP:** it should not go up after the fight or the salvage.
- **Recovery:** a Remnant ship recovered after the fight should become a corrupted one when you are back on the map.
- **Other saves:** after testing, load a save that never ran `corrupted setup`. It should have its normal skill trees.

Run `corrupted status` after the tests. It lists ships, officers, drone strength, XP and visible skill trees.
`corrupted off` restores the normal rules in that save.

If something fails, `starsector-core/starsector.log` and the `corrupted status` text are the useful things to send.

## Not in this version

Automated Ship Points, combat readiness limits, consuming cores, the conversion hullmod and the Nexerelin start come in later steps.
