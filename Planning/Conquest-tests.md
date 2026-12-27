# Conquest tests (version 0.5.0)

Start a new game for test 1. The other tests also work in a 0.4.0 save.

Install as before: delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, unzip the new one there, and leave PatchLib off.

## Tests

The console command `corrupted conquer` makes the nearest colony in the current system yours, with the same loot as a won ground battle. `corrupted marines` adds 400 marine drones and 200 supplies.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Ability bar | Start a new game and look at the first ability bar. | The Core Interface is in the last slot, on the 0 key. The distress call moved to a free slot. |
| 2 | Nexus menu | Dock at a Nexus. Press I, F and R, closing the screen each time. | They open the storage, the hangar and the refit screen. The options are storage first, hangar second, and nothing about loading drones. |
| 3 | Colony with a station | Fly to a planet with an orbital station and run `corrupted conquer`, then close the console. | A story screen opens the first time. The colony is gone and the planet has ruins. The station is still there, abandoned. |
| 4 | Convert the station | Run `corrupted materials`, fly to that station and use the Core Interface. | It becomes a Corrupted Nexus. |
| 5 | Spoils | Fly to the cargo pods beside the planet. | They hold the loot, and any AI cores and special items the colony's industries used. |
| 6 | Station colony | Conquer a colony that is only a station, without a planet. | The same as test 3, and the station can be converted. |
| 7 | Colony without a station | Conquer a colony that has no station. | The colony is gone and no station appears. |
| 8 | Real invasion | Run `corrupted marines`, defeat the defenders of a small colony and win its ground battle. | The colony is destroyed when the battle ends, like in test 3. |
| 9 | Save and load | Save and load after tests 3 to 7. | Ruins, stations and pods are unchanged. You still have no colony. |

## Good to know

- Any colony that becomes yours is destroyed, however you got it. That includes one you found yourself.
- Cargo pods from a conquest don't expire. In the core worlds an abandoned station can't be used as storage, so the spoils are never put there.
- Ships you had stored at the colony move to your first Nexus, or to your fleet if you have none.
- If you destroy a colony by bombing it, the base game decides what happens to its station. A station the colony built itself disappears.
