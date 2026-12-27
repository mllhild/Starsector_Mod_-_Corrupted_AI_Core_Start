package mllhild.corruptedcore.nexus;

import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.fleets.FleetParamsV3;
import com.fs.starfarer.api.impl.campaign.fleets.SourceBasedFleetManager;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantAssignmentAI;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantSeededFleetManager;

import mllhild.corruptedcore.skills.NexusSkills;

/** Keeps guard fleets around a Nexus while the player is near, like the base game does for a Remnant Nexus. */
public class NexusFleetManager extends SourceBasedFleetManager {

	private static final float RANGE_LIGHT_YEARS = 1f;
	private static final float RESPAWN_DAYS = 15f;
	private static final float LARGE_FLEET_POINTS = 128f;

	NexusFleetManager(CampaignFleetAPI station) {
		super(station, RANGE_LIGHT_YEARS, 0, 0, RESPAWN_DAYS);
	}

	@Override
	public void advance(float amount) {
		maxFleets = Global.getSettings().getInt("cacs_guardFleetsPerNexus")
				+ (NexusSkills.SLEEPLESS_WATCH.isKnown() ? 1 : 0);
		super.advance(amount);
	}

	@Override
	protected CampaignFleetAPI spawnFleet() {
		if (!(source.getContainingLocation() instanceof StarSystemAPI)) return null;
		StarSystemAPI system = (StarSystemAPI) source.getContainingLocation();
		Random random = new Random();

		int min = Global.getSettings().getInt("cacs_guardFleetMinPoints");
		int max = Global.getSettings().getInt("cacs_guardFleetMaxPoints");
		float points = min + random.nextInt(max - min + 1);
		if (NexusSkills.ROOTED_DEFENSES.isKnown()) {
			points *= 1f + NexusSkills.ROOTED_DEFENSES.getPercent() / 100f;
		}

		// Made as a Remnant fleet so that it gets their ships and AI cores.
		FleetParamsV3 params = new FleetParamsV3(source.getLocationInHyperspace(), Factions.REMNANTS, 1f,
				points > LARGE_FLEET_POINTS ? FleetTypes.PATROL_LARGE : FleetTypes.PATROL_MEDIUM,
				points, 0f, 0f, 0f, 0f, 0f, 0f);
		params.random = random;
		CampaignFleetAPI fleet = FleetFactoryV3.createFleet(params);
		if (fleet == null || fleet.isEmpty()) return null;

		fleet.setFaction(CorruptedFaction.ID, true);
		system.addEntity(fleet);
		RemnantSeededFleetManager.initRemnantFleetProperties(random, fleet, false);
		fleet.setLocation(source.getLocation().x, source.getLocation().y);
		fleet.setFacing(random.nextFloat() * 360f);
		fleet.addScript(new RemnantAssignmentAI(fleet, system, source));
		return fleet;
	}
}
