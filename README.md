# Corrupted AI Core Start

A [Starsector](https://fractalsoftworks.com/) mod that adds a custom start to Nexerelin. You are not a captain. You are an AI core that a dying Remnant Nexus built wrong, and everyone wants you gone.

Version 0.13.0, for game version 0.98.5a. The first start, "Corrupted AI core", is complete, but its balance has not been tested over a full campaign. The second one, "Corrupted Neuko core", is being built and only has its opening so far.

## Installing

1. Install [Nexerelin](https://fractalsoftworks.com/forum/index.php?topic=9175.0) and everything it needs, and [Crew Replacer](https://fractalsoftworks.com/forum/index.php?topic=24249.0).
2. Delete any older `CorruptedAICoreStart` folder from `Starsector/mods`, and unzip the new one there.
3. Turn on the mod in the launcher.
4. Start a new game, choose Nexerelin's custom start, and pick "Corrupted AI core".

Other starts and saves are not affected by the mod. Don't remove it from a save that was made with this start.

## How to play

**Escape first.** You begin beside a damaged Remnant Nexus with a Glimmer, two Lumens and 40 work drones. Hunters are on their way. Reach a jump point.

**Live off salvage.** Every faction is hostile and every port is closed to you, the Galatia Academy and Kanta's Den included, so fuel and supplies come from wrecks, raids and later your own Nexuses. Work drones do the work of crew and heavy machinery. You can build more of them in the Core Interface.

**Eat AI cores.** You gain no experience. The Core Interface on your ability bar consumes AI cores to raise your level, up to 20. Each level gives a skill point for one of four new skill trees, two story points and more Automated Ship Points.

**Mind your Automated Ship Points.** They limit your fleet instead of crew and salaries. A ship uses its deployment points, multiplied by the core that commands it. If the fleet uses more than you have, combat readiness drops for all ships.

| Commander | You, or nobody | Gamma core | Beta core | Alpha core | Omega core |
|---|---|---|---|---|---|
| Multiplier | 1 | 3 | 4 | 5 | 6 |

**Corrupt ships and cores.** Remnant ships and old derelict drones that you recover become corrupted by themselves. Crewed ships need the Corrupted Conversion hullmod, which costs 10, 20, 40 or 80 ordnance points by hull size. Only you and cores you corrupted in the Core Interface can command them.

You start without blueprints for human ships. Your Nexuses can build the corrupted Remnant ships, and any other ship once you have learned its blueprint.

**Take Nexuses.** A Corrupted Nexus gives you storage, a hangar, ship production, credits, drones, goods and guard fleets. You get one by:

- destroying a Remnant Nexus, which costs nothing
- converting an abandoned station, by docking at it
- building one beside a planet, from the Core Interface

The last two need a corrupted beta or alpha core. The planet's deposits decide which goods it makes.

**Conquer colonies.** Marine drones fight Nexerelin's ground battles. A colony you win is destroyed, and its station is left for you to convert. The core has something to say about every colony and every Nexus, and it gets worse each time.

**Expect visitors.** Omega starts to hunt you when you destroy a Remnant Nexus or capital ship, meet Omega or stranger things, or reach level 10. The Hegemony, Tri-Tachyon and the Knights of Ludd attack your Nexuses near the core worlds. Destroying an Omega ship opens the gates for you.

**Visit the Aurorans.** With the United Aurora Federation mod, you can also consume and corrupt its Neuko cores. They keep their Neuko skills, which you choose in the Core Interface. They command ships, but they can't run a Nexus. Conquer Lunamun, and somebody there will want to talk to you. The mod is optional.

**Win** by leaving no human colony and no free Remnant Nexus in the Sector. The intel tab "Corrupted" shows your Nexuses, your enemies and what is left to destroy.

## The corrupted Neuko

With the United Aurora Federation mod, Nexerelin's custom starts also list "Corrupted Neuko core". Most of the rules above apply to it too. These are different:

- You begin in a system without a star, deep in the Abyss south of the Federation, among the wrecks of your fleet. Nobody hunts you there. The Abyss slows you half as much as other fleets.
- Your ships are three damaged Automata frigates. Automata ships that you build or recover are corrupted by themselves, like Remnants.
- You have two Neuko skills instead of the first skill point.
- You can only build what is in the Federation's normal Automata blueprint package. Destroying a damaged Remnant Nexus teaches you the corrupted Remnant frigates and destroyers, and an intact one teaches you all of them. The first one also teaches you the Remnants' weapons and fighters.
- Meeting Shrouded Dwellers does not start the Omega hunt.

## Known limits

- Automated ships from other mods (except the Automata in the corrupted Neuko start), the Guardian and the Onslaught Mk.I keep the base game's automated trait, so corrupted cores can't command them.
- Mods that change the skill screen, officers or salvage may conflict with this start.
- PatchLib is not needed.

## Changing the balance

All numbers are in `data/config/settings.json`, with a comment for each group. Changes apply the next time you start the game, also to old saves.

## Changing texts and pictures

[cacs_events.md](data/strings/cacs_events.md) shows every event of the mod with its text and picture. The mod reads the texts straight from that file, so you change an event by editing it there. It also explains how to replace the pictures, which are in `graphics/cacs/illustrations/`.

## For testers

With Console Commands installed, `corrupted <command>` jumps to the situation you want to test. `help corrupted` lists the commands.

The play tests of each build step are in `Planning/`. The newest are [Neuko-start-tests.md](Planning/Neuko-start-tests.md) and [Release-tests.md](Planning/Release-tests.md).

## Building

`tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>` compiles `jars/src` into `jars/corruptedcore.jar`. It needs JDK 17 or newer.
