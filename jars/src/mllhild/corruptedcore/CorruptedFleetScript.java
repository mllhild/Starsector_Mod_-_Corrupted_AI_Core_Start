package mllhild.corruptedcore;

import org.apache.log4j.Logger;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Keeps the player fleet and XP within the rules while they are on. Added on every game load. */
public class CorruptedFleetScript implements EveryFrameScript {

	private static final Logger log = Global.getLogger(CorruptedFleetScript.class);

	/** XP to hold the player at, or -1 while the rules are off. */
	private long allowedXP = -1;

	@Override
	public boolean isDone() {
		return false;
	}

	@Override
	public boolean runWhilePaused() {
		return true;
	}

	@Override
	public void advance(float amount) {
		if (!CorruptedRules.isActive()) {
			allowedXP = -1;
			return;
		}
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (fleet == null) return;

		holdXP();
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			enforceShipRules(member);
		}
	}

	private void holdXP() {
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		long xp = stats.getXP();
		if (allowedXP < 0) {
			allowedXP = xp;
		} else if (xp > allowedXP) {
			log.info("Took back " + (xp - allowedXP) + " XP");
			stats.setXP(allowedXP);
		}
	}

	private void enforceShipRules(FleetMemberAPI member) {
		if (CorruptedHulls.corrupt(member)) {
			log.info("Corrupted " + member.getShipName() + ", now " + member.getHullId());
		}
		if (CorruptedHulls.isCorrupted(member) && !CoreOfficers.canCommandCorruptedShip(member.getCaptain())) {
			String name = member.getCaptain().getNameString();
			CoreOfficers.removeCaptain(member);
			Global.getSector().getCampaignUI().addMessage(
					name + " cannot command the " + member.getShipName() + ". Only corrupted cores can.");
		}
	}
}
