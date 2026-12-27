package mllhild.corruptedcore.threats;

import com.fs.starfarer.api.campaign.BaseCampaignEventListener;
import com.fs.starfarer.api.campaign.BattleAPI;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.util.Misc;

/** Notices the fights and encounters that start the Omega hunt or open the gates. */
class ThreatListener extends BaseCampaignEventListener {

	ThreatListener() {
		super(false);
	}

	@Override
	public void reportShownInteractionDialog(InteractionDialogAPI dialog) {
		if (dialog.getInteractionTarget() instanceof CampaignFleetAPI) {
			noticeStrangeShips(((CampaignFleetAPI) dialog.getInteractionTarget()).getFleetData().getMembersListCopy());
		}
	}

	@Override
	public void reportBattleOccurred(CampaignFleetAPI primaryWinner, BattleAPI battle) {
		if (!battle.isPlayerInvolved()) return;
		for (CampaignFleetAPI enemy : battle.getNonPlayerSideSnapshot()) {
			boolean remnant = Factions.REMNANTS.equals(enemy.getFaction().getId());
			for (FleetMemberAPI lost : Misc.getSnapshotMembersLost(enemy)) {
				if (isOmega(lost)) Gates.open();
				if (remnant && lost.isStation()) {
					OmegaHunt.start("You destroyed a Remnant Nexus.");
				} else if (remnant && lost.isCapital()) {
					OmegaHunt.start("You destroyed a Remnant capital ship.");
				}
			}
			noticeStrangeShips(enemy.getFleetData().getSnapshot());
		}
	}

	private static void noticeStrangeShips(Iterable<FleetMemberAPI> members) {
		for (FleetMemberAPI member : members) {
			if (isOmega(member)) {
				OmegaHunt.start("You met Omega.");
			} else if (member.getHullSpec().hasTag(Tags.THREAT) || member.getHullSpec().hasTag(Tags.DWELLER)) {
				OmegaHunt.start("You met something that should have stayed hidden.");
			}
		}
	}

	private static boolean isOmega(FleetMemberAPI member) {
		return member.getHullSpec().hasTag(Tags.OMEGA);
	}
}
