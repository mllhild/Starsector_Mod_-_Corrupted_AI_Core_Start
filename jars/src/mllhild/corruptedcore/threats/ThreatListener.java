package mllhild.corruptedcore.threats;

import com.fs.starfarer.api.campaign.BaseCampaignEventListener;
import com.fs.starfarer.api.campaign.BattleAPI;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.start.CorruptedStart;
import mllhild.corruptedcore.start.Origin;
import mllhild.corruptedcore.voice.Texts;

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
					OmegaHunt.start(Texts.get("omegaHunt.cause.nexus"));
				} else if (remnant && lost.isCapital()) {
					OmegaHunt.start(Texts.get("omegaHunt.cause.capital"));
				}
			}
			noticeStrangeShips(enemy.getFleetData().getSnapshot());
		}
	}

	private static void noticeStrangeShips(Iterable<FleetMemberAPI> members) {
		for (FleetMemberAPI member : members) {
			if (isOmega(member)) {
				OmegaHunt.start(Texts.get("omegaHunt.cause.omega"));
			} else if (member.getHullSpec().hasTag(Tags.THREAT)
					// The Neuko comes from the Dwellers, so meeting them is nothing new.
					|| member.getHullSpec().hasTag(Tags.DWELLER) && CorruptedStart.getOrigin() != Origin.NEUKO) {
				OmegaHunt.start(Texts.get("omegaHunt.cause.hidden"));
			}
		}
	}

	private static boolean isOmega(FleetMemberAPI member) {
		return member.getHullSpec().hasTag(Tags.OMEGA);
	}
}
