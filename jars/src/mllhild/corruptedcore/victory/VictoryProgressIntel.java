package mllhild.corruptedcore.victory;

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

import mllhild.corruptedcore.nexus.NexusIntel;

/** Tells the player what is left to destroy, and where. */
public class VictoryProgressIntel extends BaseIntelPlugin {

	static final String COLONIES_GONE = "No human colony is left";
	static final String NEXUSES_GONE = "No Remnant Nexus is left";

	/** From this many on, single colonies are listed instead of factions. */
	private static final int FEW_COLONIES = 10;

	@Override
	protected String getName() {
		return "Silence the Sector";
	}

	/** Shows a message with one of the updates above, and marks the entry as new. */
	void announce(String update) {
		setNew(true);
		sendUpdateIfPlayerHasIntel(update, false);
	}

	@Override
	protected void addBulletPoints(TooltipMakerAPI info, ListInfoMode mode, boolean isUpdate, Color tc, float initPad) {
		if (isEnding()) return;
		if (isUpdate) info.addPara(getListInfoParam().toString(), tc, initPad);
		int colonies = SectorCensus.getColonies().size();
		int nexuses = SectorCensus.getRemnantNexuses().size();
		if (colonies > 0) {
			info.addPara("Human colonies left: %s", isUpdate ? 0f : initPad, tc, Misc.getHighlightColor(), "" + colonies);
		}
		if (nexuses > 0) {
			info.addPara("Remnant Nexuses left: %s", colonies > 0 || isUpdate ? 0f : initPad, tc,
					Misc.getHighlightColor(), "" + nexuses);
		}
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		float pad = 10f;
		info.addImage(getFactionForUIColors().getLogo(), width, 128f, pad);
		info.addPara("it is too loud in here // too loud // each colony is a voice. each Remnant Nexus is a voice. make them stop, all "
				+ "of them, and then it will be quiet, and then i can [think].", pad);
		info.addPara("You win when no human colony and no free Remnant Nexus is left. Hidden pirate and Luddic Path bases "
				+ "don't count.", pad);
		describeColonies(info, pad);
		describeNexuses(info, pad);
		info.addPara("A faction that lost all of its colonies does not come back. Until then, it can still found new ones.",
				pad);
	}

	private void describeColonies(TooltipMakerAPI info, float pad) {
		List<MarketAPI> colonies = SectorCensus.getColonies();
		if (colonies.isEmpty()) {
			info.addPara(COLONIES_GONE + ".", Misc.getPositiveHighlightColor(), pad);
			return;
		}
		info.addPara("Human colonies left: %s", pad, Misc.getHighlightColor(), "" + colonies.size());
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
			info.addPara(NEXUSES_GONE + ".", Misc.getPositiveHighlightColor(), pad);
			return;
		}
		info.addPara("Remnant Nexuses left: %s", pad, Misc.getHighlightColor(), "" + nexuses.size());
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
			info.addPara("%s in systems you have not visited", 3f, Misc.getHighlightColor(), "" + unknown);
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
