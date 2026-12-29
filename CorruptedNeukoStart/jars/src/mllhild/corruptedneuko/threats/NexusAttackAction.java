package mllhild.corruptedneuko.threats;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignEventListener.FleetDespawnReason;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.ai.CampaignFleetAIAPI.ActionType;
import com.fs.starfarer.api.impl.campaign.MilitaryResponseScript;
import com.fs.starfarer.api.impl.campaign.MilitaryResponseScript.MilitaryResponseParams;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager.OptionalFleetData;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager.RouteData;
import com.fs.starfarer.api.impl.campaign.fleets.RouteManager.RouteSegment;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.intel.group.FGDurationAction;
import com.fs.starfarer.api.impl.campaign.intel.group.GenericRaidFGI.GenericPayloadAction;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.nexus.CorruptedFaction;
import mllhild.corruptedneuko.nexus.CorruptedNexus;
import mllhild.corruptedneuko.nexus.Nexuses;

/**
 * The part of an attack where the fleets fight for the Nexus. Works like the base game's raid on colonies: real
 * fleets if the player is near, and a comparison of strength if not.
 */
class NexusAttackAction extends FGDurationAction implements GenericPayloadAction {

	/** Real fleets get longer, because they have to find each other. */
	private static final float DAYS_FOR_REAL_FLEETS = 45f;
	private static final float HIGHEST_DAMAGE = 0.75f;

	private final CorruptedNexus nexus;
	private final StarSystemAPI system;
	/** Send the attackers and the guards to the station. */
	private final List<MilitaryResponseScript> orders = new ArrayList<MilitaryResponseScript>();
	private final IntervalUtil interval = new IntervalUtil(0.1f, 0.3f);
	private boolean begun;
	private boolean succeeded;

	NexusAttackAction(CorruptedNexus nexus, float days) {
		super(days);
		this.nexus = nexus;
		system = (StarSystemAPI) nexus.getStation().getContainingLocation();
	}

	@Override
	public void addRouteSegment(RouteData route) {
		route.addSegment(new RouteSegment(getDurDays(), system.getCenter()));
	}

	/** Called if the player never came close enough for real fleets. */
	@Override
	public void notifySegmentFinished(RouteSegment segment) {
		super.notifySegmentFinished(segment);
		autoresolve();
	}

	@Override
	public void directFleets(float amount) {
		if (!Nexuses.exists(nexus)) {
			setActionFinished(true);
			return;
		}
		super.directFleets(amount);
		if (isActionFinished()) {
			// The time is up, but the fleets were not beaten.
			intel.setFailedButNotDefeated(true);
			return;
		}
		// The source can be in the same system, and then the fleets appear one after the other.
		if (intel.isSpawning()) return;
		if (intel.getFleets().isEmpty()) {
			setActionFinished(true);
			return;
		}
		if (!begun) begin();

		interval.advance(Global.getSector().getClock().convertToDays(amount));
		if (interval.intervalElapsed() && elapsed > getOrigDurDays() && !RouteManager.isPlayerInSpawnRange(system.getCenter())) {
			autoresolve();
		}
	}

	private void begin() {
		begun = true;
		setDurDays(DAYS_FOR_REAL_FLEETS);
		for (CampaignFleetAPI fleet : intel.getFleets()) {
			fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_WAR_FLEET, true);
			fleet.getMemoryWithoutUpdate().unset(MemFlags.FLEET_BUSY);
			fleet.clearAssignments();
		}

		MilitaryResponseParams attack = new MilitaryResponseParams(ActionType.HOSTILE,
				"raid_" + nexus.getStation().getId(), intel.getFaction(), nexus.getStation(), 1f, getDurDays());
		attack.travelText = "moving to attack the Nexus";
		attack.actionText = "attacking the Nexus";
		MilitaryResponseParams defense = new MilitaryResponseParams(ActionType.HOSTILE,
				"defRaid_" + nexus.getStation().getId(), Global.getSector().getFaction(CorruptedFaction.ID),
				nexus.getStation(), 1f, getDurDays());
		defense.travelText = "returning to the Nexus";
		defense.actionText = "defending the Nexus";
		for (MilitaryResponseParams params : new MilitaryResponseParams[] {attack, defense}) {
			MilitaryResponseScript order = new MilitaryResponseScript(params);
			system.addScript(order);
			orders.add(order);
		}
	}

	private void autoresolve() {
		if (isActionFinished()) return;
		if (Nexuses.exists(nexus)) {
			float strength = ((NexusAttackIntel) intel).getStrength();
			float defense = nexus.getDefenseStrength();
			boolean won = strength > defense;
			// The Nexus is taken off the list by the listener that notices the loss of its station.
			if (won) nexus.getStation().despawn(FleetDespawnReason.OTHER, null);
			damageAttackers(Math.min(HIGHEST_DAMAGE, 0.5f * defense / Math.max(strength, 1f)));
			if (!won && intel.isSpawnedFleets()) intel.abort();
		}
		setActionFinished(true);
	}

	private void damageAttackers(float damage) {
		if (intel.isSpawnedFleets()) {
			for (CampaignFleetAPI fleet : intel.getFleets()) {
				FleetFactoryV3.applyDamageToFleet(fleet, damage, false, intel.getRandom());
			}
			return;
		}
		OptionalFleetData fleets = intel.getRoute().getExtra();
		float before = fleets.damage == null ? 0f : fleets.damage;
		fleets.damage = 1f - (1f - before) * (1f - damage);
	}

	@Override
	public void setActionFinished(boolean finished) {
		if (finished && !isActionFinished()) {
			succeeded = !Nexuses.exists(nexus);
			for (MilitaryResponseScript order : orders) {
				order.forceDone();
			}
			for (CampaignFleetAPI fleet : intel.getFleets()) {
				Misc.setFlagWithReason(fleet.getMemoryWithoutUpdate(), MemFlags.FLEET_BUSY, fleet.getId(), true, -1f);
			}
		}
		super.setActionFinished(finished);
	}

	@Override
	public float getSuccessFraction() {
		return succeeded ? 1f : 0f;
	}

	@Override
	public StarSystemAPI getWhere() {
		return system;
	}

	@Override
	public Color getSystemNameHighlightColor() {
		return Global.getSector().getFaction(CorruptedFaction.ID).getBaseUIColor();
	}
}
