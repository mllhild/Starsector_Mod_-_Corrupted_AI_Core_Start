# Victory, and two fixes (version 0.8.1)

These tests work in a 0.7.0 save. Install as before: delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, unzip the new one there, and leave PatchLib off.

## Tests

| # | Test | Do this | It works when |
|---|---|---|---|
| 0 | New game | Start a new game as the corrupted core. Load a 0.7.0 save as well. | Neither crashes. After a day, the message "Silence the Sector" appears. |
| 1 | Telepylus Station | Fly to Telepylus Station at Penelope's Star and dock. | The menu has "Convert the station into a Corrupted Nexus". It works as at any other abandoned station, and "Go back" returns to the station. |
| 2 | Tia-Ta'xet | Dock at the Abandoned Research Station there. | The same option is there. |
| 3 | Hunt notification | Run `corrupted hunt`. | A notification with an icon and a sound says "Omega sends a fleet after you" and names the Omega ships. Clicking it opens "Omega hunts you", which is marked as new. |
| 4 | Gate notification | In a save where the gates are still closed, run `corrupted shard` and destroy it. | "The gates are open" appears as a notification, and stays on the intel screen under "Corrupted" for 60 days. |
| 5 | Progress | Open "Silence the Sector" under "Corrupted". | It counts the colonies of each faction and the Remnant Nexuses. Nexuses in systems you have visited are listed by name. Nexerelin's scoreboard is gone. |
| 6 | End of the game | **In a copy of your save**, run `corrupted endgame`. | One colony and one Remnant Nexus are left. The entry shows where the colony is. No victory is announced yet. |
| 7 | First half | Go to the last colony, run `corrupted conquer`, and wait a day. | A notification says that no human colony is left. |
| 8 | Victory | Destroy the last Remnant Nexus and wait a day. `corrupted status` shows how many are left. | The victory screen opens once, with music and your statistics. You can close it and go on playing. |
| 9 | Save and load | Save and load after the victory, and wait a few days. | The screen does not come back. |

## Good to know

- You win when no human colony and no normal Remnant Nexus is left. The order doesn't matter, and it doesn't matter who destroyed them.
- Hidden pirate and Luddic Path bases don't count, and neither does a colony that Nexerelin doesn't let anyone invade.
- A faction without colonies does not come back. As long as it has one, it can found new ones.
- Nexerelin's own victories are off in this start. Other saves keep them.
- The same fix covers the Abandoned Spacedock in Kumari Kandam, the Abandoned Skyhook Anchor in Al Gebbar and Groombridge Habitat in Isirah.

## Balance

One number changed. Attacks on Nexuses grew so fast that from your fifth Nexus on, every attack would have won without you. They now start smaller, grow half as fast and stop growing at nine Nexuses.

| Nexuses | Attack size before | Attack size now | Beta core Nexus without you | Alpha core Nexus without you |
|---|---|---|---|---|
| 1 | 8 | 6 | holds | holds |
| 3 | 12 | 8 | may fall | holds |
| 6 | 18 | 11 | falls | may fall |
| 9 or more | 24 or more | 14 | falls | may fall |

The outcomes are estimates from the game's formulas. The intel entry for an attack shows the real one.

The rest needs a real campaign. These are the numbers I would watch, all in `data/config/settings.json`:

| If this happens | Change this |
|---|---|
| You run out of supplies or fuel before the first Nexus | `cacs_startingSupplies` and `cacs_startingFuel` |
| Marine drones limit how fast you can conquer | `cacs_marineDronesPerMonth` |
| Production is too slow or too fast to replace losses | `cacs_productionPerNexus` |
| Omega leaves you no time for anything else | `cacs_hunt3_days`, `cacs_hunt4_days` and `cacs_huntDuration` |
| Your fleet is too small or too large for your level | `cacs_shipPointsPerLevel` and `cacs_shipPointsPerNexus` |
