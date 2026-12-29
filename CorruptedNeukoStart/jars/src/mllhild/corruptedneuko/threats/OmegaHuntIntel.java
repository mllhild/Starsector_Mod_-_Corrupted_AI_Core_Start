package mllhild.corruptedneuko.threats;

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

import mllhild.corruptedneuko.nexus.NexusIntel;
import mllhild.corruptedneuko.voice.Texts;

/** Tells the player that Omega hunts them, why, and what to expect. */
public class OmegaHuntIntel extends BaseIntelPlugin {

	private static final Object HUNTERS_SENT = new Object();

	@Override
	protected String getName() {
		return Texts.get(isSendingUpdate() ? "omegaHunt.fleetTitle" : "omegaHunt.title");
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
			info.addPara(Texts.get("omegaHunt.active"), Misc.getNegativeHighlightColor(), initPad);
			return;
		}
		Texts.add(info, initPad, tc, "omegaHunt.fleet", "leaders", HuntTier.getCurrent().getLeaders());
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
		Texts.add(info, pad, "omegaHunt", "cause", OmegaHunt.get().getReason(), "level", "" + tier.getLevel(),
				"levels", "" + HuntTier.values().length, "leaders", tier.getLeaders(),
				"days", "" + tier.getDaysBetweenHunts());
		if (OmegaHunt.get().isFleetHunting()) {
			info.addPara(Texts.get("omegaHunt.warning"), Misc.getNegativeHighlightColor(), pad);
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
