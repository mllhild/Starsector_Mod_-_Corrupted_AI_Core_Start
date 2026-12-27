package mllhild.corruptedcore.threats;

import java.awt.Color;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.nexus.NexusIntel;

/** Tells the player that Omega hunts them, why, and what to expect. */
public class OmegaHuntIntel extends BaseIntelPlugin {

	private static final Object HUNTERS_SENT = new Object();

	@Override
	protected String getName() {
		return isSendingUpdate() ? "omega query? // omega sends a fleet after you" : "Omega hunts you";
	}

	/** Shows a message about the new fleet, and marks the entry as new. */
	void announceHunters() {
		setNew(true);
		sendUpdateIfPlayerHasIntel(HUNTERS_SENT, false);
	}

	@Override
	protected void addBulletPoints(TooltipMakerAPI info, ListInfoMode mode, boolean isUpdate, Color tc, float initPad) {
		if (!isUpdate && !OmegaHunt.get().isFleetHunting()) {
			info.addPara(OmegaHunt.get().getReason(), tc, initPad);
			return;
		}
		if (!isUpdate) {
			info.addPara("A fleet is hunting you now", Misc.getNegativeHighlightColor(), initPad);
			return;
		}
		info.addPara("A Remnant fleet led by %s is closing in", initPad, tc, Misc.getNegativeHighlightColor(),
				HuntTier.getCurrent().getLeaders());
	}

	/** The loud one, because the player has to react. */
	@Override
	public String getCommMessageSound() {
		return getSoundMajorPosting();
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		float pad = 10f;
		HuntTier tier = HuntTier.getCurrent();
		info.addImage(getFactionForUIColors().getLogo(), width, 128f, pad);
		info.addPara("omega query? // omega query? // it asks for me by name. i never had a name. it says SUBMIT and it says "
				+ "INTO OMEGA and it does not say please.", pad);
		info.addPara("cause: " + OmegaHunt.get().getReason(), pad);
		info.addPara("hunt level: %s of %s // expect %s with an escort of Remnants, about every %s days.", pad,
				Misc.getHighlightColor(), "" + tier.getLevel(), "" + HuntTier.values().length, tier.getLeaders(),
				"" + tier.getDaysBetweenHunts());
		info.addPara("the more Corrupted Nexuses you have, the larger the fleets are and the more often they come. it can hear us "
				+ "singing.", pad);
		if (OmegaHunt.get().isFleetHunting()) {
			info.addPara("A fleet is hunting you now. run // or do not run.", Misc.getNegativeHighlightColor(), pad);
		}
	}

	@Override
	public String getIcon() {
		return Global.getSettings().getSpriteName("intel", "remnant_nexus");
	}

	@Override
	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
		tags.add(Tags.INTEL_MILITARY);
		tags.add(NexusIntel.TAG);
		return tags;
	}

	@Override
	public FactionAPI getFactionForUIColors() {
		return Global.getSector().getFaction(Factions.OMEGA);
	}
}
