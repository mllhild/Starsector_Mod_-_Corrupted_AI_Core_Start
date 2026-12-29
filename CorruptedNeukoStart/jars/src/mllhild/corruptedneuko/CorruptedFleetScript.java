package mllhild.corruptedneuko;

import org.apache.log4j.Logger;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.conquest.Conquest;
import mllhild.corruptedneuko.nexus.CorruptedFaction;
import mllhild.corruptedneuko.progression.CoreInterfaceAbility;
import mllhild.corruptedneuko.progression.CoreProgression;
import mllhild.corruptedneuko.skills.ScavengerSkills;
import mllhild.corruptedneuko.start.AbyssTravel;
import mllhild.corruptedneuko.start.CorruptedStart;
import mllhild.corruptedneuko.threats.Threats;
import mllhild.corruptedneuko.victory.Victory;
import mllhild.corruptedneuko.voice.Notice;
import mllhild.corruptedneuko.voice.Texts;

/** Keeps the player's fleet and level within the rules while they are on. Added on every game load. */
public class CorruptedFleetScript implements EveryFrameScript {

	private static final Logger log = Global.getLogger(CorruptedFleetScript.class);

	private boolean globalsChanged;
	private CampaignFleetAPI lastFleet;
	private final IntervalUtil dailyInterval = new IntervalUtil(1f, 1f);

	@Override
	public boolean isDone() {
		return false;
	}

	@Override
	public boolean runWhilePaused() {
		return true;
	}

	@Override
	public void advance(float amount) {
		if (!CorruptedRules.isActive()) return;
		if (!globalsChanged) {
			CorruptedRules.changeGlobals();
			globalsChanged = true;
		}
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (fleet == null) return;

		if (CorruptedStart.isActive()) enforceStart(fleet, amount);
		CoreInterfaceAbility.fillRequestedSlot();
		CoreProgression.matchXP();
		if (!Global.getSector().isPaused()) Threats.advance(Global.getSector().getClock().convertToDays(amount));
		ScavengerSkills.matchHullRestoration(Global.getSector().getPlayerStats());
		// Lets the player recover Remnant ships after a battle. Skills can remove the tag again.
		Misc.getAllowedRecoveryTags().add(Tags.AUTOMATED_RECOVERABLE);

		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			enforceShipRules(member);
		}
		// The refit and loot screens work on their own copies, so wait until they are closed.
		CampaignUIAPI ui = Global.getSector().getCampaignUI();
		if (ui.isShowingDialog() || ui.getCurrentCoreTab() != null) return;
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			CorruptedHulls.markUnconverted(member);
		}
		discardHumans(fleet.getCargo());
		if (CorruptedStart.isActive()) HumanContacts.remove();
		Conquest.cleanseOwnColonies();
	}

	private void enforceStart(CampaignFleetAPI fleet, float amount) {
		CorruptedStart.showPendingStory();

		// The game makes a new fleet object only when the player respawns.
		if (lastFleet != null && lastFleet != fleet) CorruptedStart.replaceHumanRespawn(fleet);
		lastFleet = fleet;

		if (Global.getSector().isPaused()) return;
		AbyssTravel.apply(fleet);
		dailyInterval.advance(Global.getSector().getClock().convertToDays(amount));
		if (dailyInterval.intervalElapsed()) {
			CorruptedStart.makeEveryoneHostile();
			CorruptedStart.keepNeukoSkills();
			CorruptedFaction.setRelations();
			Victory.check();
		}
	}

	private void discardHumans(CargoAPI cargo) {
		int humans = cargo.getCrew() + cargo.getMarines();
		if (humans <= 0) return;
		cargo.removeCrew(cargo.getCrew());
		cargo.removeMarines(cargo.getMarines());
		Notice.send(Texts.get("humans.notice"), Texts.get("humans.removed", "amount", "" + humans));
	}

	private void enforceShipRules(FleetMemberAPI member) {
		if (CorruptedHulls.corrupt(member)) {
			log.info("Corrupted " + member.getShipName() + ", now " + member.getHullId());
		}
		if (CorruptedHulls.isCorrupted(member) && !CoreOfficers.canCommandCorruptedShip(member.getCaptain())) {
			String name = member.getCaptain().getNameString();
			CoreOfficers.removeCaptain(member);
			Notice.send(Texts.get("captain.notice", "ship", member.getShipName()),
					Texts.get("captain.removed", "name", name));
		}
	}
}
