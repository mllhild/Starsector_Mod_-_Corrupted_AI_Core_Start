# The opening (version 0.1.0)

This version has the opening: the menu entry, the system in the Abyss, the Automata fleet and the blueprints. AER-1A's offer, Shrouded Dweller parts and the second way to win come in later steps. Until then the goal is the same as in Corrupted AI Core Start.

These are the tests of version 0.13.0 of that mod, which had this start before it became a mod of its own. The console command is now `neuko` instead of `corrupted`.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | The menu | Open Nexerelin's custom starts, for a normal and for a random sector. | "Corrupted Neuko core" is listed, and can't be picked for a random sector. |
| 2 | The start | Pick the new entry and start the game. | The preview shows one Nakiha and two Ramas, and the Crown Princess portrait. The new intro shows two pages. |
| 3 | The system | Look around, and open the map. | You are among five Automata wrecks and a debris field. There is no star, only a rock in the middle. Your transponder is off. |
| 4 | The fleet | Open the fleet screen and run `neuko status`. | All three ships are damaged and have "Corrupted" but not "Automated". They need no crew, and you can command one. Combat readiness is normal and the fuel fits in the tanks. |
| 5 | Refit and combat | Open the refit screen of a ship, change a weapon, and save the loadout. Then run `neuko remnants` and fight. | The ships deploy, and you can fly your own. After the battle, and after saving and loading, none of them has become automated. |
| 6 | Out of the Abyss | Salvage a wreck. Take the jump point on the far side of the rock and fly north until you leave the Abyss. | The jump point works in both directions. The fleet's burn tooltip shows "Corrupted by the Dwellers" while you are in the Abyss, and it is gone after you leave. You get out with fuel left. |
| 7 | Skills | Run `neuko status`. Then run `neuko cores`, gain some levels, choose skills, reassign them on the character screen, wait a day, and run `neuko status` again. | You begin without a skill point. "Has the Neuko skills Defense Expertise and Experimental Optimization" is true both times. The character screen doesn't show them, because they belong to no skill tree. |
| 8 | Blueprints at the start | Run `neuko status`. | "Ship blueprints" lists only the seven Automata ships of the UAF's normal package. There are six weapons and six fighters. |
| 9 | Production | Get a Nexus (`neuko materials`, then build one beside a planet) and open its production screen. | It offers only those Automata ships, weapons and fighters. A ship it builds arrives corrupted and not automated. |
| 10 | Learning from a Nexus | Destroy a damaged Remnant Nexus, then an intact one. For a quick look, run `neuko blueprints` twice instead. | After the damaged one you can build Lumen, Glimmer, Fulgent and Scintilla, and Remnant weapons and fighters. After the intact one you can build all eight ships. The notification and the monologue both say so. Everything you learned is still there after saving and loading. |

If you lose the whole fleet, you get the same three damaged Automata ships again.

## Good to know

- Nexus guard fleets are still corrupted Remnants.
- The place of the system, the fuel, the number of damages per ship and the slowdown in the Abyss are in `data/config/settings.json`, in the first two groups.
- The texts are in [cncs_events.md](../data/strings/cncs_events.md) under "The beginning". The picture `birth.png` is a placeholder.
