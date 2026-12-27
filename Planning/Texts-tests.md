# Texts in one file (version 0.11.0)

The texts of all events moved out of the code into `data/strings/cacs_events.md`. Nothing about the game itself changed, so one short round is enough. Every test works in a save from 0.10.0.

| # | Test | Do this | It works when |
|---|---|---|---|
| 1 | All story screens | Run `corrupted voice` and close the console. | 28 screens follow each other: the beginning, the respawn, and the 26 monologues. No text says "missing text", and no curly brackets or stars show. |
| 2 | Edit a text | With the game still running, change a word of `colony_1` in the mod folder's `data/strings/cacs_events.md` and save the file. Run `corrupted voice` again. | The new word shows. |
| 3 | Menus | Open the Core Interface and dock at one of your Nexuses. | All options and numbers are there, and the numbers are highlighted. |
| 4 | Closed doors | Dock at a human colony, and visit the Galatia Academy. | Both show the core's text. |
| 5 | Intel | Look at the entries of the tab "Corrupted". | They read as before. |
