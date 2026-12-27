# Starsector Mod Concept: "The Defective AI Core"

## Overview
Create a total-conversion / faction-overhaul mod for **Starsector** where the player is not a human captain, but a **Defective AI Core**. The playthrough revolves around AI-only logistics, consuming AI cores for progression, converting conquered orbital infrastructure into **Corrupted Remnant Nexuses**, and surviving escalating threats from both human factions and Omega.

## Core Player Identity & Progression
- **Starting State:** Player starts as a Defective AI Core rather than a human commander.
- **Custom Skill Tree:** Replace or gate standard leadership/human-centric skills behind custom AI-compatible skills (e.g., neural routing, automated ship doctrine, core-link buffs).
- **Leveling Mechanic:** XP/leveling is tied exclusively to **consuming other AI cores** (Gamma, Beta, Alpha, or custom/Omega cores—define conversion rates and diminishing returns).
- **Zero Human Crew:** Human crew recruitment and maintenance are disabled; fleet operations rely strictly on automated ships and AI/scripted crew equivalents.

## Economy, Infrastructure & Fleet Mechanics
- **Automated Ship Overhaul:** Allow players to convert conventional hulls into automated ships at a lower cost than fabricating new automated hulls (define DP/CR/d-mod/AI-core-limit tradeoffs so vanilla balance isn't trivially broken).
- **Combat Robots:** Replace marines with autonomous combat robots for raids, boarding, and station captures.
- **Corrupted Remnant Nexus (Player-Built & Converted):**
  - Players can construct Corrupted Remnant Nexuses in orbit.
  - **Orbital Resource Scaling:** Production outputs/types depend on the celestial body orbited (e.g., gas giants, volcanic/barren worlds, asteroid belts, cryovolcanic bodies).
  - **Shared Production & Income:** Every nexus contributes to a global production capacity pool and generates credits used to manufacture ships.
- **Conquest Rules:**
  - **Colonies:** Capturing a colony **cleanses and destroys** it (no standard population/colony management).
  - **Stations:** Capturing an orbital station converts it into a **Corrupted Remnant Nexus**.

## Diplomacy, Factions & Endgame
- **Station Access Restrictions:**
  - **Human stations:** Blocked/hostile docking.
  - **AI / Remnant stations:** Rejected (docking denied; clarify whether this applies to all AI factions or only non-corrupted Remnants).
- **Escalating Threats:**
  - **Omega:** Actively hunts the player/fleet (define trigger conditions, escalation tiers, and bounty/encounter rules).
  - **Human Factions:** After a grace period/threshold, the **Hegemony**, **Tri-Tachyon**, and **Knights of Ludd** (Church Knights) launch retaliatory fleets targeting the player's Corrupted Nexuses.
- **Gate Travel Unlock:** Defeating a threshold number of **Omega shards/remnants** unlocks gate travel for the player.

## Technical & Modding Deliverables (For Implementation)
When drafting code or architecture, target Starsector's Java/JSON modding stack and address:
1. **Campaign & Character Hooks:** Custom `ModPlugin`, starting fleet/character setup, disabling human crew/officer flows, and AI-core consumption UI/interaction.
2. **Skills & Hullmods:** Custom CSV/Java skills and an "Automated Overhaul" hullmod/refit action.
3. **Market & Entity Rules:** Custom station condition/industry for Corrupted Remnant Nexuses, orbital-body scanning on placement/capture, colony saturation/destruction on capture, and docking denial rules.
4. **AI & Director Scripts:** Threat escalation manager for Omega hunters and Hegemony/Tri-Tachyon/Knights of Ludd nexus raids; gate-activation listener tied to Omega kill counts.

## Open Design Questions to Resolve
- How does salvage/fuel/supplies work without human crew (custom commodities or modified automated-ship maintenance)?
- Can you still salvage ship weapons/hulls from debris fields, or only print via nexus production capacity?
- Do Corrupted Nexuses have defensive fleets/stations, or do they rely on player response to raids?
- What happens to story missions/campaign quests that expect a human captain or market contact?
