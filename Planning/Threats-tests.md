# Damaged Nexuses, threats and gates (version 0.7.0)

These tests work in a 0.6.0 save. When it loads, each Nexus that runs on a beta core turns into a damaged one. The hunt starts at once if you are already at level 10, and attacks start if you already have three Nexuses.

Install as before: delete the old `CorruptedAICoreStart` folder from `Starsector/mods`, unzip the new one there, and leave PatchLib off.

## Tests

`corrupted status` now shows the state of the hunt, the attacks and the gates. Look at it before and after each trigger.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Damaged Nexus | Build a Nexus with a corrupted beta core, or load a save that has one. Look at the station's tooltip. | It is called "Nexus (Damaged)", has a beta core as commander and misses its shields. The intel entry says damaged. |
| 2 | Repaired by an alpha core | Dock there and replace the beta core with a corrupted alpha core. | It is now an intact Nexus with an alpha core. Storage, orbit and guard fleets are unchanged. |
| 3 | The hunt starts | In a save where the hunt has not started, run `corrupted capital` and destroy the Radiant. | "Omega hunts you" appears once under "Corrupted" on the intel screen and gives the reason. |
| 4 | It starts only once | Trigger it again in another way, such as `corrupted shard`. | There is still one entry, with the first reason. |
| 5 | Other triggers | From an earlier save each time: reach level 10, destroy a Remnant Nexus, or meet a shard. | Each starts the hunt with its own reason. |
| 6 | Hunters | Run `corrupted hunt`, then flee into hyperspace. | A Remnant fleet with an Omega ship follows you through the jump point. |
| 7 | Gates | Run `corrupted shard`, destroy it, then visit two gates. | A message says that the gates are open. You can scan both and travel between them. Before that, there was no option to scan. |
| 8 | Attack while you are away | With a Nexus, run `corrupted attack` and stay far away from it. | The intel entry names the faction, the system, the days until arrival and the likely outcome. The outcome fits what the entry predicted. |
| 9 | Attack while you are there | Run `corrupted attack` again and wait beside the Nexus. | The fleets arrive and fight the station and its guards. You can join, and the entry ends as defeated, failed or successful. |
| 10 | The first attack comes by itself | Have a third Nexus, or play until day 180, and wait up to 15 days. | An attack is announced without the command. |
| 11 | Save and load | Save and load during a hunt and during an attack. | Both go on as before. |

## Good to know

**Omega hunt**

- It starts when you destroy a Remnant Nexus or a Remnant capital ship, meet Omega, Threat or Shrouded Dweller ships, or reach level 10.
- One fleet hunts you at a time. It gives up after 40 days, and the next one comes later.

| Nexuses | Omega ships | Remnant escort | Days until the next hunt |
|---|---|---|---|
| 0 to 2 | 1 shard | 40 points | 60 |
| 3 to 5 | 2 shards | 80 points | 45 |
| 6 to 9 | 1 facet and 1 shard | 130 points | 30 |
| 10 or more | 1 tesseract and 2 shards | 200 points | 20 |

**Attacks on Nexuses**

- The Hegemony, Tri-Tachyon and the Knights of Ludd attack, as long as they have a colony to start from. The Knights can use one of the Luddic Church.
- They only attack Nexuses within 30,000 units of the center of the map.
- One attack happens at a time. You hear about it 15 days before the fleets leave, and the next one follows 60 to 90 days after it is over.
- The attack grows with the number of your Nexuses. If you are not there, the stronger side wins. A lost Nexus moves its storage to another one, as before.
- An attack is called off if you conquer the colony it starts from before the fleets leave.

These numbers are proposals. All except the numbers of Omega ships are in `data/config/settings.json`.
