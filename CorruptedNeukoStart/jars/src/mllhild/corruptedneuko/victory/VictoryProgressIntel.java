package mllhild.corruptedneuko.victory;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.nexus.NexusIntel;
import mllhild.corruptedneuko.voice.Texts;

/** Tells the player what is left to destroy, and where. */
public class VictoryProgressIntel extends BaseIntelPlugin {

	/** Ids of the texts for the two updates. */
	static final String COLONIES_GONE = "progress.coloniesGone";
	static final String NEXUSES_GONE = "progress.nexusesGone";

	/** From this many on, single colonies are listed instead of factions. */
	private static final int FEW_COLONIES = 10;

	@Override
	protected String getName() {
		return Texts.get("progress.title");
	}

	/** Shows a message with one of the updates above, and marks the entry as new. */
	void announce(String update) {
		setNew(true);
		sendUpdateIfPlayerHasIntel(update, false);
	}

	@Override
	protected void addBulletPoints(TooltipMakerAPI info, ListInfoMode mode, boolean isUpdate, Color tc, float initPad) {
		if (isEnding()) return;
		if (isUpdate) info.addPara(Texts.get(getListInfoParam().toString()), tc, initPad);
		int colonies = SectorCensus.getColonies().size();
		int nexuses = SectorCensus.getRemnantNexuses().size();
		if (colonies > 0) {
			Texts.add(info, isUpdate ? 0f : initPad, tc, "progress.colonies", "amount", "" + colonies);
		}
		if (nexuses > 0) {
			Texts.add(info, colonies > 0 || isUpdate ? 0f : initPad, tc, "progress.nexuses", "amount", "" + nexuses);
		}
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		float pad = 10f;
		info.addImage(getFactionForUIColors().getLogo(), width, 128f, pad);
		Texts.add(info, pad, "progress");
		describeColonies(info, pad);
		describeNexuses(info, pad);
		Texts.add(info, pad, "progress.footer");
	}

	private void describeColonies(TooltipMakerAPI info, float pad) {
		List<MarketAPI> colonies = SectorCensus.getColonies();
		if (colonies.isEmpty()) {
			info.addPara(Texts.get(COLONIES_GONE), Misc.getPositiveHighlightColor(), pad);
			return;
		}
		Texts.add(info, pad, "progress.colonies", "amount", "" + colonies.size());
		bullet(info);
		if (colonies.size() <= FEW_COLONIES) {
			for (MarketAPI colony : colonies) {
				info.addPara(colony.getName() + ", " + getPlace(colony.getContainingLocation()), 3f,
						colony.getFaction().getBaseUIColor(), colony.getName());
			}
		} else {
			Map<String, Integer> counts = new TreeMap<String, Integer>();
			for (MarketAPI colony : colonies) {
				String faction = Misc.ucFirst(colony.getFaction().getDisplayName());
				counts.put(faction, counts.containsKey(faction) ? counts.get(faction) + 1 : 1);
			}
			for (Map.Entry<String, Integer> faction : counts.entrySet()) {
				info.addPara(faction.getKey() + ": %s", 3f, Misc.getHighlightColor(), "" + faction.getValue());
			}
		}
		unindent(info);
	}

	private void describeNexuses(TooltipMakerAPI info, float pad) {
		List<CampaignFleetAPI> nexuses = SectorCensus.getRemnantNexuses();
		if (nexuses.isEmpty()) {
			info.addPara(Texts.get(NEXUSES_GONE), Misc.getPositiveHighlightColor(), pad);
			return;
		}
		Texts.add(info, pad, "progress.nexuses", "amount", "" + nexuses.size());
		bullet(info);
		int unknown = 0;
		for (CampaignFleetAPI nexus : nexuses) {
			LocationAPI location = nexus.getContainingLocation();
			if (location instanceof StarSystemAPI && !((StarSystemAPI) location).isEnteredByPlayer()) {
				unknown++;
			} else {
				info.addPara(Misc.ucFirst(getPlace(location)), 3f);
			}
		}
		if (unknown > 0) {
			Texts.add(info, 3f, "progress.unknown", "amount", "" + unknown);
		}
		unindent(info);
	}

	private static String getPlace(LocationAPI location) {
		return location instanceof StarSystemAPI ? ((StarSystemAPI) location).getNameWithLowercaseTypeShort()
				: "hyperspace";
	}

	@Override
	public String getIcon() {
		return Global.getSettings().getSpriteName("intel", "hostilities");
	}

	@Override
	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
		tags.add(NexusIntel.TAG);
		return tags;
	}

	@Override
	public IntelSortTier getSortTier() {
		return isEnding() ? super.getSortTier() : IntelSortTier.TIER_2;
	}
}
