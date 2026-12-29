package mllhild.corruptedneuko;

import java.util.Random;

import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.FleetAssignment;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.fleets.FleetParamsV3;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantSeededFleetManager;
import com.fs.starfarer.api.util.Misc;

/** Remnant fleets that chase the player within one star system. */
public final class RemnantHunters {

	private static final float HUNT_DAYS = 30f;
	private static final float GUARD_DAYS = 100000f;

	private RemnantHunters() {
	}

	/**
	 * Spawns a fleet at an offset from the player. After the hunt it guards the given entity, or leaves the game
	 * if that is null. Returns null if the game could not create a fleet.
	 */
	public static CampaignFleetAPI spawn(CampaignFleetAPI player, float points, float offsetX, float offsetY,
			SectorEntityToken guard) {
		FleetParamsV3 params = new FleetParamsV3(player.getLocationInHyperspace(), Factions.REMNANTS, 1f,
				FleetTypes.PATROL_SMALL, points, 0f, 0f, 0f, 0f, 0f, 0f);
		CampaignFleetAPI fleet = FleetFactoryV3.createFleet(params);
		if (fleet == null || fleet.isEmpty()) return null;

		player.getContainingLocation().addEntity(fleet);
		fleet.setLocation(player.getLocation().x + offsetX, player.getLocation().y + offsetY);
		RemnantSeededFleetManager.initRemnantFleetProperties(new Random(), fleet, false);
		fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE, true);
		Misc.makeHostile(fleet);

		fleet.addAssignment(FleetAssignment.INTERCEPT, player, HUNT_DAYS);
		if (guard != null) {
			fleet.addAssignment(FleetAssignment.ORBIT_AGGRESSIVE, guard, GUARD_DAYS);
		} else {
			fleet.addAssignment(FleetAssignment.GO_TO_LOCATION_AND_DESPAWN, fleet.getContainingLocation()
					.createToken(fleet.getLocation()), GUARD_DAYS);
		}
		return fleet;
	}
}
