package mllhild.corruptedneuko.nexus;

import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.fleets.FleetParamsV3;
import com.fs.starfarer.api.impl.campaign.fleets.SourceBasedFleetManager;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.missions.hub.HubMissionWithTriggers.OfficerQuality;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantAssignmentAI;
import com.fs.starfarer.api.impl.campaign.procgen.themes.RemnantSeededFleetManager;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.skills.NexusSkills;

/** Keeps guard fleets around a Nexus while the player is near, like the base game does for a Remnant Nexus. */
public class NexusFleetManager extends SourceBasedFleetManager {

	private static final float RANGE_LIGHT_YEARS = 1f;
	private static final float RESPAWN_DAYS = 15f;
	private static final float LARGE_FLEET_POINTS = 90f;
	/** About what AI cores and good ships add to a guard fleet's points. */
	private static final float STRENGTH_PER_POINT = 1.5f;

	NexusFleetManager(CampaignFleetAPI station) {
		super(station, RANGE_LIGHT_YEARS, 0, 0, RESPAWN_DAYS);
	}

	@Override
	public void advance(float amount) {
		CorruptedNexus nexus = Nexuses.find(source);
		if (nexus != null) maxFleets = nexus.getGuardFleetLimit();
		respawnDelay = NexusSkills.SLEEPLESS_WATCH.isKnown() ? RESPAWN_DAYS / 2f : RESPAWN_DAYS;
		super.advance(amount);
	}

	/** 1 means no damaged ships. Rises with the number of Nexuses. */
	static float getShipQuality() {
		return Math.min(1f, Global.getSettings().getFloat("cncs_guardFleetBaseQuality")
				+ Nexuses.getCount() * Global.getSettings().getFloat("cncs_guardFleetQualityPerNexus"));
	}

	/** Few Nexuses only have simple cores for their guards. Null is the mix a Remnant fleet has. */
	private static OfficerQuality getCoreQuality() {
		if (Nexuses.getCount() >= Global.getSettings().getInt("cncs_nexusesForAlphaGuards")) return null;
		if (Nexuses.getCount() >= Global.getSettings().getInt("cncs_nexusesForBetaGuards")) {
			return OfficerQuality.AI_BETA_OR_GAMMA;
		}
		return OfficerQuality.AI_GAMMA;
	}

	private static float getSizeMultiplier() {
		return NexusSkills.ROOTED_DEFENSES.isKnown() ? 1f + NexusSkills.ROOTED_DEFENSES.getPercent() / 100f : 1f;
	}

	/** Whether the player is close enough for the guard fleets of this station to exist. */
	static boolean isActive(CampaignFleetAPI station) {
		return Misc.getDistanceLY(station, Global.getSector().getPlayerFleet()) <= RANGE_LIGHT_YEARS;
	}

	/** Estimated strength of one guard fleet, for when there are none to measure. */
	static float getAverageStrength() {
		float points = (Global.getSettings().getInt("cncs_guardFleetMinPoints")
				+ Global.getSettings().getInt("cncs_guardFleetMaxPoints")) / 2f;
		return points * getSizeMultiplier() * STRENGTH_PER_POINT;
	}

	@Override
	protected CampaignFleetAPI spawnFleet() {
		if (!(source.getContainingLocation() instanceof StarSystemAPI)) return null;
		StarSystemAPI system = (StarSystemAPI) source.getContainingLocation();
		Random random = new Random();

		int min = Global.getSettings().getInt("cncs_guardFleetMinPoints");
		int max = Global.getSettings().getInt("cncs_guardFleetMaxPoints");
		float points = (min + random.nextInt(max - min + 1)) * getSizeMultiplier();

		// Made as a Remnant fleet so that it gets their ships and AI cores.
		FleetParamsV3 params = new FleetParamsV3(source.getLocationInHyperspace(), Factions.REMNANTS,
				getShipQuality(),
				points > LARGE_FLEET_POINTS ? FleetTypes.PATROL_LARGE : FleetTypes.PATROL_MEDIUM,
				points, 0f, 0f, 0f, 0f, 0f, 0f);
		params.random = random;
		params.aiCores = getCoreQuality();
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
