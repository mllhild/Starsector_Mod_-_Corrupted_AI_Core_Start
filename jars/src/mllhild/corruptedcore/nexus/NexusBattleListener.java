package mllhild.corruptedcore.nexus;

import java.util.ArrayList;
import java.util.Collections;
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

import mllhild.corruptedcore.voice.Deed;
import mllhild.corruptedcore.voice.MonologueDialog;
import mllhild.corruptedcore.voice.Notice;

/** Turns every Remnant Nexus the player destroys into a corrupted one, and notices when the player loses one. */
class NexusBattleListener extends BaseCampaignEventListener {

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
		private boolean done;

		Conversion(CampaignFleetAPI station) {
			// The player fought it, so they are in the same place even if the station was already removed.
			location = Global.getSector().getPlayerFleet().getContainingLocation();
			position = new Vector2f(station.getLocation());
			orbit = station.getOrbit() == null ? null : station.getOrbit().makeCopy();
			planet = station.getOrbitFocus();
		}

		@Override
		public void advance(float amount) {
			if (done || Global.getSector().getCampaignUI().isShowingDialog()) return;
			done = true;
			String system = location.getNameWithNoType();
			String outcome;
			if (Nexuses.isOrbited(planet)) {
				outcome = "The broken Nexus is lost. " + planet.getName()
						+ " already has a Corrupted Nexus, and one is all it can hold.";
			} else {
				Nexuses.found(location, position, orbit);
				outcome = "The broken Nexus in " + system + " is yours now. It is damaged until you give it a corrupted "
						+ "alpha core.";
			}
			Notice.send("Remnant Nexus in " + system + " // arm offline // voice [replaced]", outcome);
			MonologueDialog.showWhenFree(Deed.REMNANT_NEXUS.commit(system), Collections.singletonList(outcome),
					"Listen to what is left of it");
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
