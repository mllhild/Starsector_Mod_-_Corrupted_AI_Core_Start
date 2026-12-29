package mllhild.corruptedneuko.nexus;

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

import mllhild.corruptedneuko.Drones;
import mllhild.corruptedneuko.voice.Texts;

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
		return Texts.get("nexusIntel.title", "name", nexus.getSystemName());
	}

	@Override
	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
		float pad = 10f;
		info.addImage(getFactionForUIColors().getLogo(), width, 128f, pad);
		if (nexus.getPlanet() == null) {
			Texts.add(info, pad, "nexusIntel.noPlanet");
		} else {
			Texts.add(info, pad, "nexusIntel.planet", "planet", nexus.getPlanet().getName());
		}
		Texts.add(info, pad, nexus.hasAlphaCore() ? "nexusIntel.intact" : "nexusIntel.damaged",
				"limit", "" + nexus.getGuardFleetLimit());

		Texts.add(info, pad, "nexusIntel.output");
		bullet(info);
		for (Map.Entry<String, Integer> goods : NexusEconomy.getMonthlyGoods(nexus.getPlanet()).entrySet()) {
			Texts.add(info, 3f, "nexusIntel.goods", "amount", "" + goods.getValue(),
					"goods", getCommodityName(goods.getKey()));
		}
		info.addPara("%s", 3f, Misc.getHighlightColor(), Misc.getDGSCredits(NexusEconomy.getIncomePerNexus()));
		Texts.add(info, 3f, "nexusIntel.capacity", "capacity", Misc.getDGSCredits(NexusEconomy.getCapacityPerNexus()));
		unindent(info);

		Texts.add(info, pad, "nexusIntel.storage");
		bullet(info);
		addDrones(info, Drones.MARINE_DRONE, NexusEconomy.getMarineDroneLimit());
		addDrones(info, Drones.WORK_DRONE, NexusEconomy.getWorkDroneLimit());
		Texts.add(info, 3f, "nexusIntel.ships",
				"amount", "" + nexus.getStorage().getMothballedShips().getMembersListCopy().size());
		unindent(info);
	}

	private void addDrones(TooltipMakerAPI info, String id, int limit) {
		Texts.add(info, 3f, "nexusIntel.drones", "amount", "" + (int) nexus.getStorage().getCommodityQuantity(id),
				"limit", "" + limit, "drones", getCommodityName(id));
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
