# Starting blueprints and the UAF (version 0.12.0)

Tests 1 and 2 need a new game. The others work in any save with this start, but a save from before you turned on the United Aurora Federation has no Lunamun.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | Blueprints at the start | Start a new game and run `corrupted status`. | "Ship blueprints" lists only the eight corrupted Remnant ships. Weapons and fighters are unchanged. |
| 2 | Learning a ship | Learn a ship blueprint, save, and load. Run `corrupted status` again. | The learned ship is on the list, and the human ships from before are still gone. A Nexus offers the learned ship for production. |
| 3 | Without the UAF | Turn the UAF off, start a new game, and open the Core Interface. | The game starts, and the Core Interface has no option for Neukos. |
| 4 | Conquer Lunamun | Turn the UAF on and start a new game. Fly to Lunamun in the Aoi system, run `corrupted conquer` beside it, and close the console. | First the monologue about the colony, then the conversation with AER-1A. Her portrait changes after you react to her. At the end her core is in your cargo, and a notification says so. |
| 5 | Other answers | Load an older save and run `corrupted aer1a`. | You can choose the other answers. |
| 6 | "Save" cores | Run `corrupted cores`, open the Core Interface and choose "Visit the Neukos". Let AER-1A save one core of each kind. | Gamma, beta and alpha cores become Courtesan, Princess and Crown Princess cores. Omega cores are not offered. |
| 7 | Corrupt a Neuko | Run `corrupted neukos`. Corrupt one of each type there. | Each one shows its icon and has its own portrait. It has the UAF's core skill and 4, 5 or 6 Neuko skills. |
| 8 | Choose skills | On the skill page, point at the icons, then remove a skill and pick another one. Do it again later with "Choose the skills of a corrupted Neuko". | The icons explain the skills. You can't pick more than the officer's level. The fleet screen shows the new skills. |
| 9 | Make AER-1A an officer | Choose "Decide what to do with AER-1A's core" and make her an officer. Give her a ship and fight a battle. | She is level 8, has the two Empress skills and 8 Neuko skills, and commands the ship. She still saves cores. |
| 10 | Not for stations | With corrupted Neukos but no corrupted beta or alpha core, try to build or convert a Nexus. | Both core options are off. |
| 11 | Consume | Consume a Neuko core. In a save you don't need, choose to consume AER-1A too. | The Neukos count 1, 3 and 8 points, like gamma, beta and alpha cores. AER-1A counts 25, and the game asks first. |
