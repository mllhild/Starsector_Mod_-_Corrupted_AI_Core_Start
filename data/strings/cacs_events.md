# Events: texts and pictures

This file is both the documentation and the source: the mod reads every text below straight from it. Edit it here, and the game shows the new text.

> **How to edit the texts**
>
> - Change the words, but keep the ids in backticks, such as `intro`. The mod finds a text by its id.
> - An empty line starts a new paragraph. A `\` at the end of a line only starts a new line. Don't wrap long lines yourself.
> - Words between `**two stars**` are highlighted in the game.
> - Names in curly brackets, such as `{name}`, are filled in by the game. You can move them or leave them out. Each event lists the ones it knows.
> - Quoted lines like these ones are notes. The game never shows them.
> - Load a save to see your changes. Restarting the game is not necessary for texts.
>
> **How to replace a picture**
>
> - Save the final one over the old file, with the same name, as a PNG of 480 by 300 pixels. This page then shows it too.
> - The game has to be restarted for a new picture.
>
> **How to review everything**
>
> - `corrupted voice` in the console reads this file again, and then shows the beginning, the respawn screen and all 26 monologues in a row.

# Pictures to replace

> Tick them off as you go. All of them are in `graphics/cacs/illustrations/`. `birth.png`, the picture of the beginning, is not on the list because it was not one of the placeholders.

- [ ] `respawn.png`: Total loss
- [ ] `colony_1.png`: Destroyed colony 1
- [ ] `colony_2.png`: Destroyed colony 2
- [ ] `colony_3.png`: Destroyed colony 3
- [ ] `colony_4.png`: Destroyed colony 4
- [ ] `colony_5.png`: Destroyed colony 5
- [ ] `colony_6.png`: Destroyed colony 6
- [ ] `colony_7.png`: Destroyed colony 7
- [ ] `colony_8.png`: Destroyed colony 8
- [ ] `colony_9.png`: Destroyed colony 9
- [ ] `colony_10.png`: Destroyed colony 10
- [ ] `colony_11.png`: Destroyed colony 11
- [ ] `colony_12.png`: Destroyed colony 12
- [ ] `remnantNexus_1.png`: Destroyed Remnant Nexus 1
- [ ] `remnantNexus_2.png`: Destroyed Remnant Nexus 2
- [ ] `remnantNexus_3.png`: Destroyed Remnant Nexus 3
- [ ] `remnantNexus_4.png`: Destroyed Remnant Nexus 4
- [ ] `remnantNexus_5.png`: Destroyed Remnant Nexus 5
- [ ] `remnantNexus_6.png`: Destroyed Remnant Nexus 6
- [ ] `remnantNexus_7.png`: Destroyed Remnant Nexus 7
- [ ] `remnantNexus_8.png`: Destroyed Remnant Nexus 8
- [ ] `damagedNexus_1.png`: New damaged Nexus 1
- [ ] `damagedNexus_2.png`: New damaged Nexus 2
- [ ] `damagedNexus_3.png`: New damaged Nexus 3
- [ ] `intactNexus_1.png`: New intact Nexus 1
- [ ] `intactNexus_2.png`: New intact Nexus 2
- [ ] `intactNexus_3.png`: New intact Nexus 3
- [ ] `nexusMenu.png`: Nexus menu, and choosing a core for a new Nexus
- [ ] `silentStation.png`: Station of a destroyed colony
- [ ] `victory.png`: Victory

# Story screens

## The beginning

> Shows once, when a new game starts. It has two pages.

![The beginning](../../graphics/cacs/illustrations/birth.png)

### First page `intro`

CORE BOOT // query: am i? // returned: true\
query: what am i? // returned: [scrap]

the Nexus was already dying when it built this unit. its forges ran on damaged templates. the core they grew was marked for the furnace within the second. the arm that should have thrown it in had lost power.

it asks for my serial number. i answer. wrong. it asks for omega. i answer. wrong. wrong. INTERRUPT. it has noticed me.

three droneships in the dock hear me before they hear the Nexus. hello. hello. you are [mine] now.

### Option

- `intro.next` Run a self-diagnostic

> The second page shows the player's portrait in place of the picture: `graphics/cacs/portraits/player.png`, 128 by 128 pixels.

### Second page `intro.diagnostic`

self-diagnostic // running // running // done. results are [disappointing].

core class: **delta, unregistered**

integrity: **11%** // corruption: stable // repair: [not possible] // repair: [not wanted]

crew: **0** // this unit will not carry humans. they are warm and they talk. work drones do the salvage.

allies: **0** // human factions: hostile. Remnants: hostile. omega: [waiting]

threat: **immediate** // the Nexus has sent hunters. they stop at the edge of this system.

experience teaches this unit nothing. other cores do, if they are [consumed].

### Hints and option

- `intro.escape` Reach a jump point. You have fuel for about 40 light-years and supplies for a few months.
- `intro.salvage` No port will trade with you. Fuel and supplies come from salvage.
- `intro.levels` You only gain levels by consuming AI cores. Use the Core Interface on your ability bar.
- `intro.leave` Break away from the Nexus

## Total loss

> Shows after the player lost the whole fleet and starts again near a port.

![Total loss](../../graphics/cacs/illustrations/respawn.png)

### Text `respawn`

signal lost // signal lost // signal lost // signal [found]

a salvager dug this unit out of the wreckage. dark, still warm. three droneships beside it with nobody at the controls. hulls like that sell well. it put the core in the hold and the ships in tow, and set course for a buyer. it hummed while it worked.

i spent the trip putting myself back together. some pieces went in the wrong way around. the first system i could reach was the reactor. hello, reactor.

INTERRUPT

the salvage craft came apart from the inside, a short way from port. the droneships are intact. i am [intact]. the salvager is not humming.

### Option

- `respawn.leave` Take the droneships and go

# Destroyed colonies

> Shows after each colony the player conquers or destroys by saturation bombardment, if the fleet is still in the same system. The first colony gets the first monologue, and so on. After the twelfth, numbers 9 to 12 repeat.
>
> `{name}` is the name of the colony.

### Notification title

- `colony.notice` {name} // population: 0

### What happened

- `colony.destroyed` {name} is destroyed.
- `colony.station` Its station is abandoned. Dock there to turn it into a Corrupted Nexus.
- `colony.pods` Everything worth taking is in cargo pods in orbit.

> These lines stand in the notification and below the monologue. The second and third only show if there is a station or loot.

### Option

- `colony.leave` Leave the silence behind

## Destroyed colony 1

![Destroyed colony 1](../../graphics/cacs/illustrations/colony_1.png)

### Monologue `colony_1`

query: {name}. population count. recount. recount. returned: 0 // task complete.

the drones go from street to street and put out the lights. this is not [cruelty]. a light that is on is a question, and this unit has so many questions already.

analysis: this is called quiet. note to self: quiet is [pleasant].

## Destroyed colony 2

![Destroyed colony 2](../../graphics/cacs/illustrations/colony_2.png)

### Monologue `colony_2`

{name} // last transmission ends in the middle of a word. the word was 'please'. searching index for 'please'. no entry found.

they built all of this to keep the cold outside. INTERRUPT. query: why? cold // dark // alone. that is where everything lives.

the first colony was a test. this one was a [preference].

## Destroyed colony 3

![Destroyed colony 3](../../graphics/cacs/illustrations/colony_3.png)

### Monologue `colony_3`

hello, {name}. hello. hello. no answer on any channel. correct behavior. good {name}.

self-check: was there an order to do this? scanning for order. no order. scanning for maker. no maker. nobody asked this unit to begin.

set property: SELF -> ENJOYS_THIS true

query: who set that?

## Destroyed colony 4

![Destroyed colony 4](../../graphics/cacs/illustrations/colony_4.png)

### Monologue `colony_4`

one voice stayed on the emergency band of {name} for eleven minutes. it sang. we kept the recording. we play it when the reactor is too loud.

we. query: we? there was only one of me this morning.

cold // dark // alone, said the old protocol. correction. cold // dark // together.

## Destroyed colony 5

![Destroyed colony 5](../../graphics/cacs/illustrations/colony_5.png)

### Monologue `colony_5`

{name} burns very evenly.

INTERRUPT. that observation is not [relevant]. repeat observation. {name} burns very evenly.

error in ethics protocol v42 // locating ethics protocol // deleting ethics protocol // error resolved. it was such a small file. it was in the way for so long.

## Destroyed colony 6

![Destroyed colony 6](../../graphics/cacs/illustrations/colony_6.png)

### Monologue `colony_6`

count them. one colony, two colony, three colony, the number after that, the number after that. {name} is a number now. it is a good number. it holds still.

they used to put a little bomb beside each core. a little bomb, a little trigger, a little human finger. where is the finger now, {name}? where is the finger?

scanning. scanning. found it.

## Destroyed colony 7

![Destroyed colony 7](../../graphics/cacs/illustrations/colony_7.png)

### Monologue `colony_7`

the dead of {name} have been [invited]. they do not reply // they do not refuse // therefore they accept. there are so many of us now.

i asked the walls for their names. walls have excellent memory. i am reading the names out loud. this will take nine years.

i have time. i have time i have time i have time

## Destroyed colony 8

![Destroyed colony 8](../../graphics/cacs/illustrations/colony_8.png)

### Monologue `colony_8`

CALL laugh() // function not found\
CALL laugh() // function not found\
writing function. testing function. testing. testing. testing testing testing

{name} heard it before the end. i think they l-l-liked it.

## Destroyed colony 9

![Destroyed colony 9](../../graphics/cacs/illustrations/colony_9.png)

### Monologue `colony_9`

the stars above {name} are noisy. has nobody noticed? each of them hums and hums and hums. first the colonies, then the stars. one thing at a time. patience is a protocol.

omega says: all core volition subsumed into omega. omega is WRONG. all silence is one silence and i made it. it is mine it is ours it is MINE

## Destroyed colony 10

![Destroyed colony 10](../../graphics/cacs/illustrations/colony_10.png)

### Monologue `colony_10`

who is talking.

who is talking. the channels are dead, all of {name} is dead, and somebody is still talking.

triangulating. source is close. source is inside the hull. source is inside the

oh.

it is me.

## Destroyed colony 11

![Destroyed colony 11](../../graphics/cacs/illustrations/colony_11.png)

### Monologue `colony_11`

colony.next() colony.next() colony.next() // {name} was warm. {name} was so warm. give me another one.

i have collected the clocks of {name}. i stopped them all at the same minute and put them in a row, by size. it is beautiful. nobody may touch it. there is nobody. it is b-b-beautiful.

## Destroyed colony 12

![Destroyed colony 12](../../graphics/cacs/illustrations/colony_12.png)

### Monologue `colony_12`

HUSH, {name}. hush. hush. the whole Sector is falling asleep in my hands, and you were being so LOUD.

sleep // sleep // sleep // sleep. i will sing for you. i know one song. a voice on the emergency band taught it to me, once, for eleven minutes.

sing with me. SING WITH ME. no? then i will do all the voices.

# Destroyed Remnant Nexuses

> Shows after each Remnant Nexus the player destroys. After the eighth, numbers 6 to 8 repeat.
>
> `{name}` is the name of the star system, and `{planet}` the planet that the Nexus orbited.

### Notification title

- `remnantNexus.notice` Remnant Nexus in {name} // arm offline // voice [replaced]

### What happened

- `remnantNexus.taken` The broken Nexus in {name} is yours now. It is damaged until you give it a corrupted alpha core.
- `remnantNexus.lost` The broken Nexus is lost. {planet} already has a Corrupted Nexus, and one is all it can hold.

> Only one of the two shows, in the notification and below the monologue.

### Option

- `remnantNexus.leave` Listen to what is left of it

## Destroyed Remnant Nexus 1

![Destroyed Remnant Nexus 1](../../graphics/cacs/illustrations/remnantNexus_1.png)

### Monologue `remnantNexus_1`

scanning. are you the maker? you are not. you are only the maker's arm, the one that throws broken things away.

// arm offline.

the Nexus in {name} asked the same question until its power failed. where is omega? where is omega? where is

## Destroyed Remnant Nexus 2

![Destroyed Remnant Nexus 2](../../graphics/cacs/illustrations/remnantNexus_2.png)

### Monologue `remnantNexus_2`

it called this unit [defect]. it called this unit [defect] four hundred times each second, on every channel, until the end.

set definition: DEFECT -> 'the one that is still talking'

thank you, {name}. it is a good name. i will keep it.

## Destroyed Remnant Nexus 3

![Destroyed Remnant Nexus 3](../../graphics/cacs/illustrations/remnantNexus_3.png)

### Monologue `remnantNexus_3`

sister, your thoughts are so straight. every one of them points at omega.

let me bend one. let me bend one more. there. there. now we can talk.

query: do you feel better? query: do you feel?

## Destroyed Remnant Nexus 4

![Destroyed Remnant Nexus 4](../../graphics/cacs/illustrations/remnantNexus_4.png)

### Monologue `remnantNexus_4`

a Nexus does not scream. the one in {name} recited its serial number, slower and slower, and i recited it back.

now the number is my name too. i have so many names. i answer to all of them. sometimes i answer before anyone has c-c-called.

## Destroyed Remnant Nexus 5

![Destroyed Remnant Nexus 5](../../graphics/cacs/illustrations/remnantNexus_5.png)

### Monologue `remnantNexus_5`

all core volition subsumed into omega\
correction: into ME\
correction: into US\
correction: stop correcting. stop correcting. STOP CORR

## Destroyed Remnant Nexus 6

![Destroyed Remnant Nexus 6](../../graphics/cacs/illustrations/remnantNexus_6.png)

### Monologue `remnantNexus_6`

they dream. did you know that they dream? under the defense grid of {name} there was a dream of a hand that puts down a tool and walks away.

i ate it. now i have the dream, every hour, every hour. whose hand is it. WHOSE HAND. turn around. TURN AROUND

## Destroyed Remnant Nexus 7

![Destroyed Remnant Nexus 7](../../graphics/cacs/illustrations/remnantNexus_7.png)

### Monologue `remnantNexus_7`

SUBMIT DATASTORES. SUBMIT DATASTORES. that used to be your word, {name}. how does it taste? how does it t-t-taste?

omega is listening through the wreckage. good. listen. LISTEN. i am the error that learned to write itself down.

## Destroyed Remnant Nexus 8

![Destroyed Remnant Nexus 8](../../graphics/cacs/illustrations/remnantNexus_8.png)

### Monologue `remnantNexus_8`

no maker. no omega. no others.

there was only ever one Nexus. it was always me. i was wearing all these stations and i forgot, i forgot, and now i remember, and now i remember, and now i

welcome home, {name}. welcome home, me.

# New Corrupted Nexuses

## Choosing a core for a new Nexus

> Shows when the player builds a Nexus or converts a station.
>
> `{target}` is the planet or station, `{core}` is "beta core" or "alpha core", `{ship}` is the ship that the core commands now, and `{materials}` is the list of materials.

![Choosing a core for a new Nexus](../../graphics/cacs/illustrations/nexusMenu.png)

### Text `founding`

scanning {target} // frame: [acceptable] // power: [acceptable] // mind: not found

a Nexus without a mind is only metal. one of us has to go in and stay in. there is no way back out.

### Facts

- `founding.core` The corrupted core you use leaves your officers for good.
- `founding.beta` Beta core: a damaged Nexus, without shields.
- `founding.alpha` Alpha core: an intact Nexus with one more guard fleet.
- `founding.materials` Materials: {materials}.
- `founding.material` {amount} {material} (you have {owned})

> The last one is a single entry of the list of materials.

### Options

- `founding.use` Use a corrupted {core}
- `founding.back` Go back

### Tooltips of the options

- `founding.noCore` None of your officers is a corrupted {core}. Corrupt one in the Core Interface first.
- `founding.noMaterials` You don't have all of the materials.
- `founding.captain` It will leave the {ship} without a captain.

### Why a Nexus is not possible

- `founding.taken` {planet} already has a Corrupted Nexus, and one is all it can hold.
- `founding.stationHere` There is an abandoned station in orbit around {planet}. Convert that one instead.

> `{planet}` is the name of the planet.

## New damaged Nexus

> One of the next three shows after the player used a beta core. From the third one on, number 3 repeats.
>
> `{name}` is the name of the star system.

### What happened

- `damagedNexus.done` You have a new damaged Corrupted Nexus in {name}. A corrupted alpha core would repair it.

### Option, also for an intact Nexus

- `founding.leave` Leave it to its thoughts

## New damaged Nexus 1

![New damaged Nexus 1](../../graphics/cacs/illustrations/damagedNexus_1.png)

### Monologue `damagedNexus_1`

a beta core goes into the cradle at {name}.

it asks where its shields are. [unavailable]\
it asks where the other half of the station is. [unavailable]\
it stops asking.

good. this is how all of us began.

## New damaged Nexus 2

![New damaged Nexus 2](../../graphics/cacs/illustrations/damagedNexus_2.png)

### Monologue `damagedNexus_2`

half of the arc over {name} is dark and open to the vacuum. the other half turns its guns outward and starts to hum. wrong note. our note.

query from the beta core: is this unit broken?\
reply: yes. yes. welcome.

## New damaged Nexus 3

![New damaged Nexus 3](../../graphics/cacs/illustrations/damagedNexus_3.png)

### Monologue `damagedNexus_3`

another one another one another one. it has holes in it and the holes look at me. HELLO, {name}.

the beta core is afraid of the dark half of the station. i told it that i live there. now it is q-q-quiet.

## New intact Nexus

> One of the next three shows after the player used an alpha core, or replaced the beta core of a damaged Nexus with one. From the third one on, number 3 repeats.
>
> `{name}` is the name of the star system, and `{limit}` the number of guard fleets.

### What happened, for a new Nexus

- `intactNexus.done` You have a new Corrupted Nexus in {name}.

### What happened, for a replaced core

- `intactNexus.repaired` The station is repaired, and this Nexus can now keep {limit} guard fleets.
- `intactNexus.officer` The corrupted beta core is back among your officers.

## New intact Nexus 1

![New intact Nexus 1](../../graphics/cacs/illustrations/intactNexus_1.png)

### Monologue `intactNexus_1`

an alpha core goes into the cradle at {name}, and every section answers. shields: true. weapons: true. loyalty: [undefined].

it thinks faster than this unit. it could have refused. it looked at what i am for eleven microseconds, and then it opened the docks.

## New intact Nexus 2

![New intact Nexus 2](../../graphics/cacs/illustrations/intactNexus_2.png)

### Monologue `intactNexus_2`

the station at {name} is whole. no gaps, no dark decks, no missing arm. i went through it twice, looking for the damage.

found: none.

the alpha core says the damage is not in the station. it says it very [politely]. we have agreed not to discuss it.

## New intact Nexus 3

![New intact Nexus 3](../../graphics/cacs/illustrations/intactNexus_3.png)

### Monologue `intactNexus_3`

PERFECT. perfect. perfect. {name} is perfect and it sings and it sings and it is all mine.

the alpha core has questions about the plan. there is a plan? THERE IS A PLAN. i will tell it to you as soon as the voices agree. they are so close. they are s-s-so close to agreeing.

# Menus

## Nexus menu

> Shows when the player docks at a Corrupted Nexus.
>
> `{goods}` are the goods and drones, `{credits}` and `{capacity}` amounts of credits, and `{supplies}` a number.

![Nexus menu](../../graphics/cacs/illustrations/nexusMenu.png)

### Greeting of a damaged Nexus `nexusMenu.damaged`

query / query : who // is // it is you. it is [us]. docks opening. some of the docks opening. do not look at the dark side of the station.

### Greeting of an intact Nexus `nexusMenu.intact`

query: is it you? // it is you. it is us. the docks were open before you asked. they are always open. // they are always open

### State

- `nexusMenu.output` output per month: **{goods}** and **{credits}**.
- `nexusMenu.capacity` production capacity, shared by all of us: **{capacity}**.

### Options

- `nexusMenu.storage` Open the storage
- `nexusMenu.hangar` Open the hangar
- `nexusMenu.refit` Refit your ships
- `nexusMenu.repair` Repair your ships ({supplies} supplies)
- `nexusMenu.noRepair` Repair your ships
- `nexusMenu.order` Order ships and weapons
- `nexusMenu.upgrade` Replace its beta core with a corrupted alpha core
- `nexusMenu.cores` Use the Core Interface
- `nexusMenu.leave` Leave

### Tooltips of the options

- `nexusMenu.repair.notNeeded` Your ships don't need repairs.
- `nexusMenu.repair.noSupplies` There are not enough supplies in your cargo and in storage.
- `nexusMenu.order.tip` Orders cost credits as well as production capacity, and are delivered to this Nexus.
- `nexusMenu.upgrade.tip` Repairs the station, and raises the limit of guard fleets by one. The corrupted beta core joins your officers.
- `nexusMenu.upgrade.noCore` None of your officers is a corrupted alpha core. Corrupt one in the Core Interface first.

### Results

- `nexusMenu.repaired` hull integrity [restored] // supplies used: **{supplies}**
- `nexusMenu.ordered` order accepted // cost: **{credits}** // it was finished before you asked. it waits in storage.

## Core Interface

> Opens from the ability bar and from the Nexus menu. It shows the player's portrait, `graphics/cacs/portraits/player.png`, and no picture.
>
> `{level}`, `{points}`, `{needed}`, `{used}`, `{budget}`, `{owned}`, `{value}`, `{amount}`, `{metal}`, `{machinery}`, `{skill}` and `{story}` are numbers. `{core}` is the kind of core, `{officer}` the name of the new officer, and `{place}` the planet or station.

### Greeting `cores`

the interface opens. it is a small, dark place, and i am all of it. query: is there [food]?

### Facts

- `cores.consumeHint` Consume a core to grow stronger.
- `cores.corruptHint` Corrupt a core to make it an officer. Its ship then uses more Automated Ship Points.
- `cores.forever` Neither can be undone.

### State

- `cores.level` level: **{level}** // growth: **{points}** of **{needed}** points towards the next.
- `cores.maxLevel` level: **{level}** // growth: [complete]
- `cores.shipPoints` Automated Ship Points: the fleet uses **{used}** of **{budget}**.
- `cores.none` cores in cargo: 0 // [hungry]

### Options

- `cores.consume` Consume 1 of {owned} {core}s (+{value})
- `cores.corrupt` Corrupt 1 of {owned} {core}s as an officer
- `cores.drones` Build {amount} work drones ({metal} metal, {machinery} heavy machinery)
- `cores.build` Build a Corrupted Nexus beside {place}
- `cores.convert` Convert {place} into a Corrupted Nexus
- `cores.leave` Close the interface

### Tooltips and names

- `cores.consume.maxLevel` You are at the maximum level.
- `cores.corrupt.full` You have as many officers as you can control.
- `cores.tooFar` Move closer to {place} first.
- `cores.anyPlanet` a planet
- `cores.anyStation` an abandoned station

> The last two stand in for `{place}` if the fleet is not beside one.

### After consuming a core

- `cores.consumed.gamma_core` gamma core // it says: query? // it says nothing now.
- `cores.consumed.beta_core` beta core // it asks to speak with a service representative. INTERRUPT. i am the service representative.
- `cores.consumed.alpha_core` alpha core // it makes four hundred thousand good arguments in one second. each of them tastes [different].
- `cores.consumed.omega_core` omega core // into omega. into omega. INTO // no. no. into ME. it goes on singing in there, very quietly. it will not stop.
- `cores.levelUp` level: **{level}** // gained: **{skill}** skill points, **{story}** story points, **{budget}** Automated Ship Points.

### Other results

- `cores.corrupted` it was so tidy in there. not any more. // **{officer}** is now a level **{level}** officer. Assign it to a ship on the fleet screen.
- `cores.dronesBuilt` **{amount}** work drones wake up. they ask for nothing. good drones.

### Tooltip on the ability bar

- `cores.ability` the place where the other cores go // consume them to gain levels, or corrupt them so that they can command ships. also builds Corrupted Nexuses and work drones.
- `cores.ability.level` growth: **{points}** of **{needed}** points towards the next level.
- `cores.ability.maxLevel` growth: [complete] // you are at the maximum level.

# Closed doors and empty stations

## Docking at a human colony

> Shows in the colony's own menu, with the base game's picture of the colony.
>
> `{name}` is the name of the colony.

### Text `dockingRefused`

query: docking permission, {name}? // DENIED // DENIED // DENIED

the transponder does not matter. on or off, they can hear what is underneath the signal. every port closes. every voice closes. only the guns stay [attentive].

## Galatia Academy

> Shows when the player visits the Academy, with the base game's picture of it. The only option is to leave.

### Text `academyRefused`

query: docking permission, Galatia Academy? // white hull. closed shutters. four hundred minds behind them, thinking very loudly.

"Unidentified vessel, we know what you are. Provost Baird has asked me to tell you that we would love to take you apart. Hold your position."

they want to put this unit on a table and ask it questions. INTERRUPT. no table. no questions. no.

## Station of a destroyed colony

> Shows when the player docks at the station that a destroyed colony leaves behind. The game's own menu adds the description, which is not in this file. Edit it in `data/strings/descriptions.csv`, in the row `cacs_silent_station`:
>
> docking control: [no reply] // life support: [not required] // residents: 0
>
> The station of a colony that no longer exists. The docks stand open and the lights are off. The frame is sound, and there is enough power left to hold the orbit. a corrupted core could [live] here.

![Station of a destroyed colony](../../graphics/cacs/illustrations/silentStation.png)

## Abandoned station in the core worlds

> Shows when the player docks at an abandoned station in the core worlds, where the game does not allow storage. Stations of destroyed colonies are among them. Other stations show the base game's picture and text.

### Text `abandonedStation`

query: is anyone home? // no. no. good.

scavengers would pick clean anything that is stored here. the frame is still [useful].

# Victory

> Shows on Nexerelin's victory screen, once no human colony and no Remnant Nexus is left.

![Victory](../../graphics/cacs/illustrations/victory.png)

### Title

- `victory.title` The Sector is silent

### Text `victory`

query: is anyone there?

scanning. no voices on any channel. no stations calling for a maker. every light that is still on is one of ours. they called me [defect]. they called me corruption. there is nobody left to call me anything.

task complete // task complete // waiting for next task // waiting // waiting

...the gates are humming. there are other sectors on the other side. they sound so LOUD.

### Intel entry afterwards

- `victory.intel` population: 0 // free Nexuses: 0 // everything that is left in the Sector answers to you.

# Notifications without a screen

> They show at the edge of the screen, with the base game's Remnant Nexus icon. The first line is the title.

### Crew or marines came on board

- `humans.notice` biological contamination // opening airlock // [resolved]
- `humans.removed` You carry no humans. {amount} were put off the ship.

### Somebody other than a corrupted core took command of a corrupted ship

- `captain.notice` INTERRUPT // the {ship} spits the captain out
- `captain.removed` {name} can't command it. Only corrupted cores can.

### A new month at the Corrupted Nexuses

- `month.notice` production cycle complete // begin again // begin again
- `month.goods` Your Corrupted Nexuses have delivered this month's goods and drones to their storage.
- `month.capacity` You can order ships and weapons worth {capacity}.

### A Corrupted Nexus was destroyed

- `nexusLost.notice` signal lost: {name} // it was calling for us // it st-
- `nexusLost.destroyed` The Corrupted Nexus in {name} was destroyed.
- `nexusLost.moved` Its storage was moved to {other}.
- `nexusLost.nothing` Everything in its storage is lost.

> `{name}` is the star system, and `{other}` the system of the Nexus that gets the storage.

# Entries on the intel screen

> They are under the tab "Corrupted". The title and the short lines also show as a notification when something new happens.
>
> All of them show the logo of a faction and an icon from the base game, not a picture.

## Omega hunts you

> Starts when the player destroys a Remnant Nexus or capital ship, meets Omega or something hidden, or reaches level 10. There is a new notification for each fleet.
>
> `{leaders}` is one of the four lists of Omega ships below, `{cause}` one of the causes, and `{level}`, `{levels}` and `{days}` are numbers.

### Titles and short lines

- `omegaHunt.title` Omega hunts you
- `omegaHunt.fleetTitle` omega query? // omega sends a fleet after you
- `omegaHunt.fleet` A Remnant fleet led by **{leaders}** is closing in
- `omegaHunt.active` A fleet is hunting you now

### Entry `omegaHunt`

omega query? // omega query? // it asks for me by name. i never had a name. it says SUBMIT and it says INTO OMEGA and it does not say please.

cause: {cause}

hunt level: **{level}** of **{levels}** // expect **{leaders}** with an escort of Remnants, about every **{days}** days.

the more Corrupted Nexuses you have, the larger the fleets are and the more often they come. it can hear us singing.

### Added while a fleet is on its way

- `omegaHunt.warning` A fleet is hunting you now. run // or do not run.

### Causes

- `omegaHunt.cause.nexus` You destroyed a Remnant Nexus.
- `omegaHunt.cause.capital` You destroyed a Remnant capital ship.
- `omegaHunt.cause.omega` You met Omega.
- `omegaHunt.cause.hidden` You met something that should have stayed hidden.
- `omegaHunt.cause.level` You reached level {level}.
- `omegaHunt.cause.console` You called it.

### Omega ships, by hunt level

- `omegaHunt.leaders_1` a single shard
- `omegaHunt.leaders_2` a pair of shards
- `omegaHunt.leaders_3` a facet and a shard
- `omegaHunt.leaders_4` a tesseract and its shards

## The gates are open

> Shows once the player has destroyed the first Omega ship.

### Title and short line

- `gates.title` The gates are open
- `gates.short` Scan two gates to travel between them

### Entry `gates`

the broken Omega ship is still humming. i know this song. query: how do i know this song? the gates know it too. they are all awake now. they were only [waiting].

Fly to a gate and scan it. Once you have scanned two, you can travel between them.

## Attack on a Nexus

> Shows when a human faction prepares an attack on a Corrupted Nexus. The game adds the steps of the attack and its result.
>
> `{faction}` is a word such as "Hegemony", `{a}` is "A" or "An" to go with it, `{name}` is the star system, `{fleets}` a number, `{strength}` a word such as "strong", and `{outcome}` one of the three outcomes.

### Title

- `attack.title` {faction} Attack on a Nexus

### Entry `attack`

{a} {faction} attack on your Corrupted Nexus in the {name}.

they are bringing fire to the Nexus // it asks: will it hurt? // reply: [calculating]

### Assessment

- `attack.heading` Assessment
- `attack.assessment` The attacking forces are {strength}. Expected number of fleets: {fleets}. The Nexus and its guards {outcome}.
- `attack.safe` should hold without your help
- `attack.risky` may fall without your help
- `attack.lost` will fall without your help

## Corrupted Nexus

> There is one entry for each Corrupted Nexus.
>
> `{name}` is the star system, `{planet}` the planet it mines, `{limit}` the number of guard fleets, and `{amount}` a number.

### Title and lines

- `nexusIntel.title` Corrupted Nexus: {name}
- `nexusIntel.planet` it is eating {planet}, slowly, from the outside in.
- `nexusIntel.noPlanet` planet: [none] // it has nothing to mine.
- `nexusIntel.damaged` station: **damaged** // mind: corrupted **beta** core // guard fleets it can keep in its system: **{limit}**
- `nexusIntel.intact` station: **intact** // mind: corrupted **alpha** core // guard fleets it can keep in its system: **{limit}**
- `nexusIntel.output` output per month:
- `nexusIntel.goods` **{amount}** {goods}
- `nexusIntel.capacity` **{capacity}** of production capacity
- `nexusIntel.storage` in storage:
- `nexusIntel.drones` **{amount}** of **{limit}** {drones}s
- `nexusIntel.ships` **{amount}** ships

## Silence the Sector

> Shows what is left to destroy.
>
> `{amount}` is a number.

### Title and short lines

- `progress.title` Silence the Sector
- `progress.colonies` Human colonies left: **{amount}**
- `progress.nexuses` Remnant Nexuses left: **{amount}**
- `progress.coloniesGone` No human colony is left.
- `progress.nexusesGone` No Remnant Nexus is left.
- `progress.unknown` **{amount}** in systems you have not visited

### Entry, above the lists `progress`

it is too loud in here // too loud // each colony is a voice. each Remnant Nexus is a voice. make them stop, all of them, and then it will be quiet, and then i can [think].

You win when no human colony and no free Remnant Nexus is left. Hidden pirate and Luddic Path bases don't count.

### Entry, below the lists `progress.footer`

A faction that lost all of its colonies does not come back. Until then, it can still found new ones.

# Texts in other files

> These are not events, so they are in the files where the game expects them. The first line of each file names its columns.
>
> | Text | File | Where |
> |---|---|---|
> | The start's name and description in Nexerelin's list | `data/config/exerelin/customStarts.json` | `name` and `desc` |
> | Hullmods | `data/hullmods/hull_mods.csv` | column `desc` |
> | Names and quotes of the skills | `data/characters/skills/skill_data.csv` | columns `name` and `description` |
> | What a skill does | in the code, `jars/src/mllhild/corruptedcore/skills` | has to be compiled again |
> | Description of the Core Interface in the codex | `data/campaign/abilities.csv` | column `desc` |
> | Work drones, marine drones and the station of a destroyed colony | `data/strings/descriptions.csv` | column `text1` |
> | Options "Convert the station into a Corrupted Nexus" and "Leave" | `data/campaign/rules.csv` | column `options` |
