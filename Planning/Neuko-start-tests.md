# The corrupted Neuko start, step 1 (version 0.13.0)

This version has the opening of the second start: the menu entry, the system in the Abyss, the Automata fleet and the blueprints. AER-1A's offer, Shrouded Dweller parts and the second way to win come in later steps. Until then this start has the same goal as the first one.

All tests except 1 and 11 need a new game with "Corrupted Neuko core".

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Only with the UAF | Turn the UAF off and open Nexerelin's custom starts. Turn it on and look again. | Without the UAF, only "Corrupted AI core" is listed. With it, "Corrupted Neuko core" is listed too, and can't be picked for a random sector. |
| 2 | The start | Pick the new entry and start the game. | The preview shows one Nakiha and two Ramas, and the Crown Princess portrait. The new intro shows two pages. |
| 3 | The system | Look around, and open the map. | You are among five Automata wrecks and a debris field. There is no star, only a rock in the middle. Your transponder is off. |
| 4 | The fleet | Open the fleet screen and run `corrupted status`. | All three ships are damaged and have "Corrupted" but not "Automated". They need no crew, and you can command one. Combat readiness is normal and the fuel fits in the tanks. |
| 5 | Refit and combat | Open the refit screen of a ship, change a weapon, and save the loadout. Then run `corrupted remnants` and fight. | The ships deploy, and you can fly your own. After the battle, and after saving and loading, none of them has become automated. |
| 6 | Out of the Abyss | Salvage a wreck. Take the jump point on the far side of the rock and fly north until you leave the Abyss. | The jump point works in both directions. The fleet's burn tooltip shows "Corrupted by the Dwellers" while you are in the Abyss, and it is gone after you leave. You get out with fuel left. |
| 7 | Skills | Run `corrupted status`. Then run `corrupted cores`, gain some levels, choose skills, reassign them on the character screen, wait a day, and run `corrupted status` again. | You begin without a skill point. "Has the Neuko skills Defense Expertise and Experimental Optimization" is true both times. The character screen doesn't show them, because they belong to no skill tree. |
| 8 | Blueprints at the start | Run `corrupted status`. | "Ship blueprints" lists only the seven Automata ships of the UAF's normal package. There are six weapons and six fighters. |
| 9 | Production | Get a Nexus (`corrupted materials`, then build one beside a planet) and open its production screen. | It offers only those Automata ships, weapons and fighters. A ship it builds arrives corrupted and not automated. |
| 10 | Learning from a Nexus | Destroy a damaged Remnant Nexus, then an intact one. For a quick look, run `corrupted blueprints` twice instead. | After the damaged one you can build Lumen, Glimmer, Fulgent and Scintilla, and Remnant weapons and fighters. After the intact one you can build all eight ships. The notification and the monologue both say so. Everything you learned is still there after saving and loading. |
| 11 | The first start | Start a new game with "Corrupted AI core", and load an older save. | Nothing has changed: the start beside the Nexus, the intro, and the production list with all eight Remnant ships. |

If you lose the whole fleet, you get the same three damaged Automata ships again.

## Good to know

- Nexus guard fleets are still corrupted Remnants in this start.
- The place of the system, the fuel, the number of damages per ship and the slowdown in the Abyss are in `data/config/settings.json`, in the group that starts with `cacs_neukoStartX`.
- The texts are in [cacs_events.md](../data/strings/cacs_events.md) under "The beginning of the corrupted Neuko". The picture `neukoBirth.png` is a placeholder.
