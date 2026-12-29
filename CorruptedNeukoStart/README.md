# Corrupted Neuko Core Start

A [Starsector](https://fractalsoftworks.com/) mod that adds a custom start to Nexerelin. You are not a captain. You are a Neuko core of the United Aurora Federation. Shrouded Dwellers destroyed your fleet in the Abyss, and something of them stayed in you.

Version 0.1.0, for game version 0.98.5a. The opening and the rules of a corrupted core are in. AER-1A's offer, prices in Shrouded Dweller parts and the second way to win are still to come.

The mod began as a part of [Corrupted AI Core Start](https://github.com/mllhild/starsector_mod_-_corrupted_ai_core_start) and shares its rules, but it doesn't need that mod. You can turn on both.

## Installing

1. Install [Nexerelin](https://fractalsoftworks.com/forum/index.php?topic=9175.0), [Crew Replacer](https://fractalsoftworks.com/forum/index.php?topic=24249.0), the United Aurora Federation, and everything they need.
2. Delete any older `CorruptedNeukoStart` folder from `Starsector/mods`, and unzip the new one there.
3. Turn on the mod in the launcher.
4. Start a new game, choose Nexerelin's custom start, and pick "Corrupted Neuko core". It is not available in a random sector.

Other starts and saves are not affected by the mod. Don't remove it from a save that was made with this start.

## How to play

**Leave the Abyss.** You begin in a system without a star, among the wrecks of your fleet, with three damaged Automata frigates and 40 work drones. Nobody hunts you there. The jump point is on the far side of the planet, and the Federation is to the north. The Abyss slows you half as much as other fleets.

**Live off salvage.** Every faction is hostile and every port is closed to you, the Galatia Academy and Kanta's Den included, so fuel and supplies come from wrecks, raids and later your own Nexuses. Work drones do the work of crew and heavy machinery. You can build more of them in the Core Interface.

**Eat AI cores.** You gain no experience. The Core Interface on your ability bar consumes AI cores to raise your level, up to 20. Each level gives a skill point for one of four new skill trees, two story points and more Automated Ship Points. You also have two Neuko skills from the beginning, which the skill screen doesn't show.

**Mind your Automated Ship Points.** They limit your fleet instead of crew and salaries. A ship uses its deployment points, multiplied by the core that commands it. If the fleet uses more than you have, combat readiness drops for all ships.

| Commander | You, or nobody | Gamma core | Beta core | Alpha core | Omega core |
|---|---|---|---|---|---|
| Multiplier | 1 | 3 | 4 | 5 | 6 |

**Corrupt ships and cores.** Automata ships, Remnant ships and old derelict drones that you recover become corrupted by themselves. Crewed ships need the Corrupted Conversion hullmod, which costs 10, 20, 40 or 80 ordnance points by hull size. Only you and cores you corrupted in the Core Interface can command them.

**Learn to build.** Your Nexuses can build what you have blueprints for. You begin with the Federation's normal Automata package. Destroying a damaged Remnant Nexus teaches you the corrupted Remnant frigates and destroyers, and an intact one teaches you all of them. The first one also teaches you the Remnants' weapons and fighters.

**Take Nexuses.** A Corrupted Nexus gives you storage, a hangar, ship production, credits, drones, goods and guard fleets. You get one by:

- destroying a Remnant Nexus, which costs nothing
- converting an abandoned station, by docking at it
- building one beside a planet, from the Core Interface

The last two need a corrupted beta or alpha core. The planet's deposits decide which goods it makes.

**Conquer colonies.** Marine drones fight Nexerelin's ground battles. A colony you win is destroyed, and its station is left for you to convert. The core has something to say about every colony and every Nexus, and it gets worse each time.

**Expect visitors.** Omega starts to hunt you when you destroy a Remnant Nexus or capital ship, meet Omega or Threat ships, or reach level 10. Shrouded Dwellers don't count. The Hegemony, Tri-Tachyon and the Knights of Ludd attack your Nexuses near the core worlds. Destroying an Omega ship opens the gates for you.

**Visit the Aurorans.** You can also consume and corrupt Neuko cores. They keep their Neuko skills, which you choose in the Core Interface. They command ships, but they can't run a Nexus. Conquer Lunamun, and somebody there will want to talk to you.

**Win** by leaving no human colony and no free Remnant Nexus in the Sector. The intel tab "Corrupted" shows your Nexuses, your enemies and what is left to destroy.

## Known limits

- Automated ships from other mods (except the Automata), the Guardian and the Onslaught Mk.I keep the base game's automated trait, so corrupted cores can't command them.
- Mods that change the skill screen, officers or salvage may conflict with this start.
- PatchLib is not needed.

## Changing the balance

All numbers are in `data/config/settings.json`, with a comment for each group. Changes apply the next time you start the game, also to old saves.

## Changing texts and pictures

[cncs_events.md](data/strings/cncs_events.md) shows every event of the mod with its text and picture. The mod reads the texts straight from that file, so you change an event by editing it there. It also explains how to replace the pictures, which are in `graphics/cncs/illustrations/`.

## For testers

With Console Commands installed, `neuko <command>` jumps to the situation you want to test. `help neuko` lists the commands.

The play tests of each build step are in `Planning/`. They are [Neuko-start-tests.md](Planning/Neuko-start-tests.md) and [Neuko-cores-tests.md](Planning/Neuko-cores-tests.md).

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedneuko.jar`. It needs JDK 17 or newer.
