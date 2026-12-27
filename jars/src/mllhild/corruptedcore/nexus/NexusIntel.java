package mllhild.corruptedcore.nexus;

import java.awt.Color;
import java.util.Map;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.Drones;

/** Shows a Nexus on the map and what it makes. */
public class NexusIntel extends BaseIntelPlugin {

	/** The name of the intel screen's filter for the Nexuses and everything that threatens the player. */
	public static final String TAG = "Corrupted";

	private final CorruptedNexus nexus;

	NexusIntel(CorruptedNexus nexus) {
		this.nexus = nexus;
	}

	CorruptedNexus getNexus() {
		return nexus;
	}

	@Override
	protected String getName() {
		return "Corrupted Nexus: " + nexus.getSystemName();
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		float pad = 10f;
		Color highlight = Misc.getHighlightColor();
		info.addImage(getFactionForUIColors().getLogo(), width, 128f, pad);
		info.addPara(nexus.getPlanet() == null ? "planet: [none] // it has nothing to mine."
				: "it is eating " + nexus.getPlanet().getName() + ", slowly, from the outside in.", pad);

		info.addPara("station: %s // mind: corrupted %s core // it keeps up to %s in its system.", pad, highlight,
				nexus.hasAlphaCore() ? "intact" : "damaged", nexus.hasAlphaCore() ? "alpha" : "beta",
				nexus.getGuardFleetLimit() + (nexus.getGuardFleetLimit() == 1 ? " guard fleet" : " guard fleets"));

		info.addPara("output per month:", pad);
		bullet(info);
		for (Map.Entry<String, Integer> goods : NexusEconomy.getMonthlyGoods(nexus.getPlanet()).entrySet()) {
			info.addPara("%s " + getCommodityName(goods.getKey()), 3f, highlight, "" + goods.getValue());
		}
		info.addPara("%s", 3f, highlight, Misc.getDGSCredits(NexusEconomy.getIncomePerNexus()));
		info.addPara("%s of production capacity", 3f, highlight,
				Misc.getDGSCredits(NexusEconomy.getCapacityPerNexus()));
		unindent(info);

		info.addPara("in storage:", pad);
		bullet(info);
		addDrones(info, Drones.MARINE_DRONE, NexusEconomy.getMarineDroneLimit());
		addDrones(info, Drones.WORK_DRONE, NexusEconomy.getWorkDroneLimit());
		info.addPara("%s ships", 3f, highlight,
				"" + nexus.getStorage().getMothballedShips().getMembersListCopy().size());
		unindent(info);
	}

	private void addDrones(TooltipMakerAPI info, String id, int limit) {
		info.addPara("%s of %s " + getCommodityName(id) + "s", 3f, Misc.getHighlightColor(),
				"" + (int) nexus.getStorage().getCommodityQuantity(id), "" + limit);
	}

	static String getCommodityName(String id) {
		return Global.getSettings().getCommoditySpec(id).getName().toLowerCase();
	}

	@Override
	public String getIcon() {
		return Global.getSettings().getSpriteName("intel", "remnant_nexus");
	}

	@Override
	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
		tags.add(Tags.INTEL_PRODUCTION);
		tags.add(TAG);
		return tags;
	}

	@Override
	public FactionAPI getFactionForUIColors() {
		return Global.getSector().getFaction(CorruptedFaction.ID);
	}

	@Override
	public SectorEntityToken getMapLocation(SectorMapAPI map) {
		return nexus.getStation();
	}

	@Override
	public boolean shouldRemoveIntel() {
		return !Nexuses.getAll().contains(nexus);
	}
}
