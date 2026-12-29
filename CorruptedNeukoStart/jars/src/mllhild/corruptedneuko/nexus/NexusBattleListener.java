package mllhild.corruptedneuko.nexus;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCampaignEventListener;
import com.fs.starfarer.api.campaign.BattleAPI;
import com.fs.starfarer.api.campaign.CampaignEventListener.FleetDespawnReason;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.OrbitAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.ids.Factions;

import mllhild.corruptedneuko.start.Blueprints;
import mllhild.corruptedneuko.voice.Deed;
import mllhild.corruptedneuko.voice.MonologueDialog;
import mllhild.corruptedneuko.voice.Notice;
import mllhild.corruptedneuko.voice.Texts;

/** Turns every Remnant Nexus the player destroys into a corrupted one, and notices when the player loses one. */
class NexusBattleListener extends BaseCampaignEventListener {

	/** Set by the base game on every damaged Nexus it places. */
	private static final String DAMAGED_KEY = "$damagedStation";

	NexusBattleListener() {
		super(false);
	}

	@Override
	public void reportFleetDespawned(CampaignFleetAPI fleet, FleetDespawnReason reason, Object param) {
		if (!fleet.isStationMode()) return;
		CorruptedNexus own = Nexuses.find(fleet);
		if (own != null) {
			Nexuses.lose(own);
			return;
		}
		if (reason != FleetDespawnReason.DESTROYED_BY_BATTLE || !(param instanceof BattleAPI)) return;
		if (!((BattleAPI) param).isPlayerInvolved()) return;
		if (!Factions.REMNANTS.equals(fleet.getFaction().getId())) return;

		Global.getSector().addTransientScript(new Conversion(fleet));
	}

	/** Waits for the battle's dialog to close, then puts a Corrupted Nexus on the old station's orbit. */
	private static class Conversion implements EveryFrameScript {

		private final LocationAPI location;
		private final Vector2f position;
		private final OrbitAPI orbit;
		private final SectorEntityToken planet;
		private final boolean damaged;
		private boolean done;

		Conversion(CampaignFleetAPI station) {
			// The player fought it, so they are in the same place even if the station was already removed.
			location = Global.getSector().getPlayerFleet().getContainingLocation();
			position = new Vector2f(station.getLocation());
			orbit = station.getOrbit() == null ? null : station.getOrbit().makeCopy();
			planet = station.getOrbitFocus();
			damaged = station.getMemoryWithoutUpdate().getBoolean(DAMAGED_KEY);
		}

		@Override
		public void advance(float amount) {
			if (done || Global.getSector().getCampaignUI().isShowingDialog()) return;
			done = true;
			String system = location.getNameWithNoType();
			String outcome;
			if (Nexuses.isOrbited(planet)) {
				outcome = Texts.get("remnantNexus.lost", "planet", planet.getName());
			} else {
				Nexuses.found(location, position, orbit);
				outcome = Texts.get("remnantNexus.taken", "name", system);
			}
			List<String> outcomes = new ArrayList<String>();
			outcomes.add(outcome);
			if (Blueprints.learnFromNexus(damaged)) {
				outcomes.add(Texts.get(damaged ? "remnantNexus.someDesigns" : "remnantNexus.allDesigns"));
			}
			Notice.send(Texts.get("remnantNexus.notice", "name", system), outcomes.toArray(new String[0]));
			MonologueDialog.showWhenFree(Deed.REMNANT_NEXUS.commit(system), outcomes,
					Texts.get("remnantNexus.leave"));
		}

		@Override
		public boolean isDone() {
			return done;
		}

		@Override
		public boolean runWhilePaused() {
			return true;
		}
	}
}
