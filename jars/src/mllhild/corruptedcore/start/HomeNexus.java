package mllhild.corruptedcore.start;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantStationFleetManager;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantThemeGenerator;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;

/** Finds the damaged Remnant Nexus the player starts at. */
final class HomeNexus {

	/** Set by the base game on every damaged Nexus it places. */
	private static final String DAMAGED_KEY = "$damagedStation";
	private static final String DAMAGED_VARIANT = "remnant_station2_Damaged";

	private HomeNexus() {
	}

	/** Returns the damaged Nexus closest to the core worlds, adding one if the sector has none. May return null. */
	static CampaignFleetAPI findOrCreate() {
		List<StarSystemAPI> systems = getSystemsByDistance(getCoreWorldsCenter());
		for (StarSystemAPI system : systems) {
			for (CampaignFleetAPI fleet : system.getFleets()) {
				if (isDamagedNexus(fleet)) return fleet;
			}
		}
		for (StarSystemAPI system : systems) {
			if (!system.hasTag(Tags.THEME_REMNANT)) continue;
			CampaignFleetAPI station = create(system);
			if (station != null) return station;
		}
		for (StarSystemAPI system : systems) {
			CampaignFleetAPI station = create(system);
			if (station != null) return station;
		}
		return null;
	}

	private static boolean isDamagedNexus(CampaignFleetAPI fleet) {
		return fleet.isStationMode() && Factions.REMNANTS.equals(fleet.getFaction().getId())
				&& fleet.getMemoryWithoutUpdate().getBoolean(DAMAGED_KEY);
	}

	/** Same station and patrols as the base game gives a system with a damaged Nexus. */
	private static CampaignFleetAPI create(StarSystemAPI system) {
		if (system.getPlanets().size() < 2) return null;

		WeightedRandomPicker<String> type = new WeightedRandomPicker<String>();
		type.add(DAMAGED_VARIANT);
		List<CampaignFleetAPI> stations = new RemnantThemeGenerator().addBattlestations(
				BaseThemeGenerator.computeSystemData(system), 1f, 1, 1, type);
		if (stations.isEmpty()) return null;

		CampaignFleetAPI station = stations.get(0);
		system.addScript(new RemnantStationFleetManager(station, 1f, 0, 3, 25f, 6, 12));
		return station;
	}

	private static List<StarSystemAPI> getSystemsByDistance(final Vector2f from) {
		List<StarSystemAPI> systems = new ArrayList<StarSystemAPI>();
		for (StarSystemAPI system : Global.getSector().getStarSystems()) {
			if (system.hasTag(Tags.THEME_CORE) || system.hasTag(Tags.THEME_HIDDEN)
					|| system.hasTag(Tags.THEME_SPECIAL)) continue;
			systems.add(system);
		}
		Collections.sort(systems, new Comparator<StarSystemAPI>() {
			@Override
			public int compare(StarSystemAPI a, StarSystemAPI b) {
				return Float.compare(Misc.getDistance(from, a.getLocation()), Misc.getDistance(from, b.getLocation()));
			}
		});
		return systems;
	}

	private static Vector2f getCoreWorldsCenter() {
		Vector2f center = new Vector2f();
		int count = 0;
		for (StarSystemAPI system : Global.getSector().getStarSystems()) {
			if (!system.hasTag(Tags.THEME_CORE)) continue;
			Vector2f.add(center, system.getLocation(), center);
			count++;
		}
		if (count > 0) center.scale(1f / count);
		return center;
	}
}
