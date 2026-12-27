# Starsector Mod Concept: "The Defective AI Core"

## Overview
Create a total-conversion / faction-overhaul mod for **Starsector** where the player is not a human captain, but a **Defective AI Core**. The playthrough revolves around AI-only logistics, consuming AI cores for progression, converting conquered orbital infrastructure into **Corrupted Remnant Nexuses**, and surviving escalating threats from both human factions and Omega.

## Core Player Identity & Progression
- **Starting State:** Player starts as a Defective AI Core rather than a human commander. Starting point is a broken Remnant Nexus, not far from the core. Player has to escape remnants as fast as possible.
A overlay explaining the situation and showing the players corrupted state 
- **Custom Skill Tree:** Replace leadership/human-centric skills with custom AI-compatible themed skills.
- **Leveling Mechanic:** XP/leveling is tied exclusively to **consuming other AI cores** (Amount of XP gained depends on consumed core level. Player max level is set at 20)
- **Zero Human Crew:** A inate hatred for humans means player fleet crew capacity set to zero. Fleet operations rely strictly on automated ships. 

## Economy, Infrastructure & Fleet Mechanics
- **Automated Ship Overhaul:** Allow players to convert conventional hulls into automated ships at a lower cost than fabricating new automated hulls (The conversion hullmod consumes 10/20/40/80 Ordenance Points).
- **Fleet Capacity:** Fleet is limited via Automated Ship Points(obtained via skills, levels and Corrupted Remnant Nexus). 
Automated Ship Point cost is calculated via: ASP = DP * (1 + RoundUp("installed AI core level"/2))
Ship max combat readiness: CRmax = 100% * Min(("Player ASP buget" / "Fleet total ASP"),1)
- **Combat Robots:** Replace marines with autonomous combat robots for raids and station captures.
- **Corrupted Remnant Nexus (Player-Built & Converted):**
  - Players can construct Corrupted Remnant Nexuses in orbit. (Requires a Beta Core, 4000 Metal, 300 Transplutonics, 300 Heavy Machinery, 300 Heavy Weapons)
  - **Orbital Resource Scaling:** Production outputs/types depend on the resources of the planet orbited (e.g., volatiles --> fuel, ore --> metal, rare ore --> transplutonics, organics --> supplies).
  - **Shared Production & Income:** Every nexus contributes to a global production capacity pool and generates credits used to manufacture ships and provides a bit of Automated Ship Points. 
  - has storage for ships and items
  - Autonomous combat robots get produced at a steady rate until a maximum number is in storage. max = (Number of **Corrupted Remnant Nexus** + 10)^2 
  Autonomous combat robot has the same strength as a marine and can also use heavy weapons like a marrine.
- **Conquest Rules:**
  - **Colonies:** Capturing a colony **cleanses and destroys** it (no standard population/colony management).
  - **Stations:** Capturing an orbital station converts it into a **Abandoned Station**.
  - **Abandoned Stations:** Can be converted into a **Corrupted Remnant Nexus** (Requires a Beta Core, 50 Transplutonics, 50 Heavy Machinery, 150 Heavy Weapons)
  - **Remnant Nexus:** Destroying any type of **Remnant Nexus** converts it into a **Corrupted Remnant Nexus**

## Diplomacy, Factions & Endgame
- **Station Access Restrictions:**
  - **Human stations:** Blocked/hostile docking.
  - **AI / Remnant stations:** non-corrupted Remnants reject and abhore the player.
  - All factions are hostile to the player (AI hating faction hate the player because it is AI. AI accepting faction hate the player because it is corruption incarnate)
- **Escalating Threats:**
  - **Omega:** Actively hunts the player/fleet
  trigger conditions: Player destroyes a Remnant Nexus or a Capital Remnant ship or encounters Omega or encounters [Super Redacted] ship or reaches level 10.
  escalation tiers: Escalates based on quantity of **Corrupted Remnant Nexus**
  encounter rules: Fleets of Remnants with at least one instance of Omega will start hunting the player
  - **Human Factions:** After a grace period/threshold, the **Hegemony**, **Tri-Tachyon**, and **Knights of Ludd** (Church Knights) launch retaliatory fleets targeting the player's Corrupted Nexuses.
  The factions only launch fleets against **Corrupted Remnant Nexus** that are close to the core world (A radius of 30000 units from the center of map)
- **Gate Travel Unlock:** Defeating a shard of **Omega** unlocks gate travel for the player. 

## Open Design Questions to Resolve
- How does salvage/fuel/supplies work without human crew? --> salvage is always considered at 100% efficiency
- Can you still salvage ship weapons/hulls from debris fields, or only print via nexus production capacity? --> Yes, you can salvege ships and weapons as normal.
- Do Corrupted Nexuses have defensive fleets/stations, or do they rely on player response to raids? --> **Corrupted Remnant Nexus** spawn remnant fleets 
- What happens to story missions/campaign quests that expect a human captain or market contact? --> Galactica quest line should be marked as resolved or disabled.

## Victory Condition
- no more human colonies AND no more normal Remnant Nexus
