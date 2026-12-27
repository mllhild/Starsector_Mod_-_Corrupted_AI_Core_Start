# The core finds its voice (version 0.10.0)

All tests except number 1 also work in a save from 0.9.0.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Quest skip | Start a new game as the corrupted core, with the second Galatia quest skipped in Nexerelin's options. | The new intro shows. The intel screen has no contacts and no Galatia Academy mission. |
| 2 | All monologues | Run `corrupted voice` and close the console. | 26 screens follow each other, each with its own picture. Tell me which texts or pictures you want changed. |
| 3 | Destroyed colony | In a system with several colonies, run `corrupted conquer` and close the console. Repeat. | Each colony gives a notification and a screen, and the core sounds crazier each time. |
| 4 | Bombed colony | Destroy a small colony with a saturation bombardment. | The same kind of screen shows once you leave the colony's menu. |
| 5 | Remnant Nexus | Destroy a Remnant Nexus. | A screen with a picture and a notification say that it is yours now. |
| 6 | Damaged Nexus | Run `corrupted materials`, then build or convert a Nexus with the beta core. | The screen for a damaged Nexus shows. |
| 7 | Intact Nexus | Install an alpha core in that Nexus, or build one with an alpha core. | The screen for an intact Nexus shows. |
| 8 | Academy | Fly to the Galatia Academy. | It refuses you, and leaving is the only option. |
| 9 | Kanta | Fly to Kanta's Den. | There is no shuttle to Kanta and no comm directory. The military options are still there. |

## Which picture is where

The numbers are the ones in the file names in `Assets/placeholder/illustrations`.

| Screen | Pictures, in order |
|---|---|
| Destroyed colony, 1 to 12 | 38, 31, 10, 29, 43, 48, 61, 56, 72, 79, 71, 100 |
| Destroyed Remnant Nexus, 1 to 8 | 12, 19, 24, 36, 46, 52, 83, 90 |
| New damaged Nexus, 1 to 3 | 26, 20, 18 |
| New intact Nexus, 1 to 3 | 30, 34, 17 |
| Respawn | 35 |
| Nexus menu | 23 |
| Station of a destroyed colony | 32 |
| Victory | 39 |

This list shows the first placeholders. `data/strings/cacs_events.md` shows the pictures that are in the mod now.

After the last monologue of a kind, the last few repeat. The intro keeps your birth picture.
