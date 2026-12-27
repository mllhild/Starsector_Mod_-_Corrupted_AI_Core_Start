# Corrupted Nexus tests (version 0.4.0)

These are the tests for that version. Costs, guard fleets and skills changed in 0.6.0, see [Nexus-changes-tests.md](Nexus-changes-tests.md).

Start a new game for these tests. The new faction and skill tiers may not work in older saves.

Install as before: delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, unzip the new one there, and leave PatchLib off.

## Tests

The console commands `corrupted materials` and `corrupted month` hand out what the tests need. `corrupted salvage` places an abandoned mining station near you.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Skill trees | Open the character screen after `corrupted cores` and a few levels. | There are four trees with ten skills each. The three tier 2 skills need 3, 5 and 7 tier 1 skills. |
| 2 | Readiness | Look at the corrupted trait of a ship while the fleet is within budget, then run `corrupted ships` and give the Radiant a corrupted alpha core. | Within budget the maximum is 70% before other bonuses. Over budget it is 70% times budget divided by use. |
| 3 | Build | Run `corrupted materials`, fly close to a planet and use the Core Interface. | The materials and one beta core are gone, a Nexus orbits the planet, and the intel screen lists it. |
| 4 | Convert | Run `corrupted salvage` and `corrupted materials`, fly to the station and use the Core Interface. | The station fades out and a Nexus takes its place. |
| 5 | Destroy | Destroy a Remnant Nexus, such as the damaged one at the start. | A Corrupted Nexus appears in the same orbit after you leave the battle screen. |
| 6 | Storage and refit | Dock at a Nexus. Store a ship and some cargo, take them out, and refit a ship. | Everything arrives, and your refits stay. |
| 7 | Production | Order a corrupted ship, a Remnant fighter and a weapon. | Credits and production capacity go down, and the order is in storage. |
| 8 | Month | Look at the storage, run `corrupted month`, look again. Then let a real month pass. | Goods and drones went up. The monthly report shows income from your Nexuses. |
| 9 | Guards | Stay near a Nexus for a few days. | Up to three friendly fleets patrol the system. They attack your enemies and leave you alone. |
| 10 | Work drones | Build work drones in the Core Interface. | 50 metal and 10 heavy machinery become 10 work drones. |
| 11 | Save and load | Save and load with a Nexus that has a ship in storage. | The Nexus, its storage, its guards and its menu still work. |

The materials weigh far more than the starting fleet can carry, so expect to move slowly until they are spent.

Run `corrupted status` after tests 5 and 11.

## Numbers to judge

One Nexus gives this each month:

| What | Amount |
|---|---|
| Credits | 40,000 |
| Production capacity | 50,000, saved up for at most 10 months |
| Supplies | 60, plus 40 for each level of organics |
| Fuel | 60, plus 60 for each level of volatiles |
| Metal | 100 for each level of ore |
| Transplutonics | 20 for each level of rare ore |
| Marine drones | 40, up to (Nexuses + 10)² in storage |
| Work drones | 20, up to 200 in storage |

It also adds 20 Automated Ship Points for as long as you hold it. A new Nexus starts with its first month of goods, drones and production capacity. All of these are in `data/config/settings.json`.

## Good to know

- Each planet can hold one Nexus you built. A Nexus that orbits something else mines the nearest planet.
- If a Nexus is destroyed, its storage moves to another Nexus. The storage of your last one is lost.
- Nobody attacks a Nexus on purpose yet. That comes with the threats in step 6.
