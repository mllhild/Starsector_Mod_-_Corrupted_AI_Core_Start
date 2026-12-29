package mllhild.corruptedneuko.threats;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.FleetAssignment;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.ai.FleetAssignmentDataAPI;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;

/**
 * Leads a fleet to the player, also through hyperspace. The game's intercept order only works on a target in sight,
 * so without sight the fleet flies to where the player was when it last got an order.
 */
class HunterAI implements EveryFrameScript {

	private static final float DAYS_PER_ORDER = 1f;
	private static final float RETREAT_DISTANCE = 10000f;
	private static final float RETREAT_DAYS = 1000f;

	private final CampaignFleetAPI fleet;
	private final IntervalUtil orders = new IntervalUtil(DAYS_PER_ORDER / 2f, DAYS_PER_ORDER);
	private float daysLeft;
	private boolean done;

	HunterAI(CampaignFleetAPI fleet, float daysLeft) {
		this.fleet = fleet;
		this.daysLeft = daysLeft;
		orders.forceIntervalElapsed();
	}

	@Override
	public void advance(float amount) {
		if (done || fleet.getBattle() != null) return;
		float days = Global.getSector().getClock().convertToDays(amount);
		daysLeft -= days;
		orders.advance(days);
		if (!orders.intervalElapsed()) return;

		CampaignFleetAPI player = Global.getSector().getPlayerFleet();
		if (player == null) return;
		if (daysLeft <= 0f) {
			retreat(player);
		} else if (fleet.getContainingLocation() == player.getContainingLocation()
				&& player.isVisibleToSensorsOf(fleet)) {
			if (isIntercepting(player)) return;
			fleet.clearAssignments();
			fleet.addAssignment(FleetAssignment.INTERCEPT, player, daysLeft, "hunting your fleet");
		} else {
			SectorEntityToken lastSeen = player.getContainingLocation().createToken(player.getLocation());
			fleet.clearAssignments();
			fleet.addAssignment(FleetAssignment.GO_TO_LOCATION, lastSeen, daysLeft, "searching for you");
		}
	}

	private boolean isIntercepting(CampaignFleetAPI player) {
		FleetAssignmentDataAPI current = fleet.getCurrentAssignment();
		return current != null && current.getAssignment() == FleetAssignment.INTERCEPT && current.getTarget() == player;
	}

	private void retreat(CampaignFleetAPI player) {
		done = true;
		Vector2f away = Misc.getUnitVectorAtDegreeAngle(
				Misc.getAngleInDegrees(player.getLocation(), fleet.getLocation()));
		SectorEntityToken exit = fleet.getContainingLocation().createToken(
				fleet.getLocation().x + away.x * RETREAT_DISTANCE, fleet.getLocation().y + away.y * RETREAT_DISTANCE);
		fleet.clearAssignments();
		fleet.addAssignment(FleetAssignment.GO_TO_LOCATION_AND_DESPAWN, exit, RETREAT_DAYS, "giving up the hunt");
	}

	@Override
	public boolean isDone() {
		return done;
	}

	@Override
	public boolean runWhilePaused() {
		return false;
	}
}
