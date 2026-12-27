# Nexus and docking changes (version 0.6.0)

These tests work in a 0.5.0 save. Guard fleets that already exist there stay until you fly away from the system, at least four light-years.

Install as before: delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, unzip the new one there, and leave PatchLib off.

## Tests

The console command `corrupted materials` now also adds a corrupted beta core and a corrupted alpha core as officers, if you have none. `corrupted salvage` places an abandoned mining station near you.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Build with a beta core | Run `corrupted materials`, fly close to a planet without a station, use the Core Interface and choose to build. | You are asked which corrupted core to use. The beta core leaves your officers, and the intel entry says one guard fleet. |
| 2 | Only one Nexus per planet | Use the Core Interface again beside the same planet. | Building is greyed out, and the tooltip says why. |
| 3 | Abandoned station in the way | Conquer a colony that has a station, then use the Core Interface beside its planet. | Building is greyed out and points to the abandoned station. Converting is possible. |
| 4 | Convert by docking | Run `corrupted materials` and dock at that station. Then try one from `corrupted salvage`, and one outside the core worlds that can be used as storage. | Each has the option to convert it into a Corrupted Nexus. "Go back" returns to the station's own menu. |
| 5 | Upgrade | Dock at a Nexus that runs on a beta core, with a corrupted alpha core among your officers, and replace its core. | The alpha core is gone, a corrupted beta core is among your officers, and the intel entry says two guard fleets. |
| 6 | Guard fleets | Stay near a beta Nexus for a few days, then near an alpha Nexus. | One fleet guards the first and two guard the second. They are much weaker than before. |
| 7 | Docking | Fly to a colony with the transponder off, then again with it on. | Both times you are refused. There is no trade, bar or repair, but the military options are still there. |
| 8 | Intel tab | Open the intel screen. | The tab "Corrupted" lists every Nexus and shows it on the map. |
| 9 | Save and load | Save and load, then look at tests 5 and 8 again. | Nothing changed. |

## Good to know

- Guard fleets are 40 to 80 points instead of 60 to 130. Rooted Defenses now makes them 50% larger instead of 25%.
- Ship quality starts at 50% with one Nexus and rises by 10% with each further one, so guards have fewer damaged ships. They only have gamma cores at first, beta cores from three Nexuses, and alpha cores from six.
- Sleepless Watch used to add a guard fleet. It now replaces destroyed guard fleets twice as fast, because only alpha cores raise the limit.
- A Nexus from an older save, and one you gain by destroying a Remnant Nexus, counts as running on a beta core.
- Destroying a Remnant Nexus beside a planet that already has a Corrupted Nexus does not give you a second one.
