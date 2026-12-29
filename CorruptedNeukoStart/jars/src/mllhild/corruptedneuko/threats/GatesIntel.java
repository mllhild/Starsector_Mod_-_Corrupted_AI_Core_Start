package mllhild.corruptedneuko.threats;

import java.awt.Color;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;

import mllhild.corruptedneuko.nexus.NexusIntel;
import mllhild.corruptedneuko.voice.Texts;

/** Tells the player that they can use gates now, and how. Goes away after a while. */
public class GatesIntel extends BaseIntelPlugin {

	private static final float DAYS_SHOWN = 60f;

	/** An entry that is about to end can't be added, so the countdown starts afterwards. */
	static void add() {
		GatesIntel intel = new GatesIntel();
		Global.getSector().getIntelManager().addIntel(intel);
		intel.endAfterDelay(DAYS_SHOWN);
	}

	@Override
	protected String getName() {
		return Texts.get("gates.title");
	}

	/** Not grayed out while it is shown. */
	@Override
	public Color getTitleColor(ListInfoMode mode) {
		return getFactionForUIColors().getBaseUIColor();
	}

	@Override
	protected void addBulletPoints(TooltipMakerAPI info, ListInfoMode mode, boolean isUpdate, Color tc, float initPad) {
		info.addPara(Texts.get("gates.short"), tc, initPad);
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		float pad = 10f;
		info.addImage(getFactionForUIColors().getLogo(), width, 128f, pad);
		Texts.add(info, pad, "gates");
	}

	@Override
	public IntelSortTier getSortTier() {
		return IntelSortTier.TIER_3;
	}

	@Override
	public String getIcon() {
		return Global.getSettings().getSpriteName("intel", "gate_active");
	}

	@Override
	public String getCommMessageSound() {
		return getSoundMajorPosting();
	}

	@Override
	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
		tags.add(NexusIntel.TAG);
		return tags;
	}
}
