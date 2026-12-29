package mllhild.corruptedneuko.start;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.CargoAPI.CargoItemType;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.SpecialItemData;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.AbilityPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.GateEntityPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Abilities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Items;
import com.fs.starfarer.api.impl.campaign.missions.academy.GABaseMission;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldParams;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldSource;
import com.fs.starfarer.api.impl.campaign.tutorial.GalatianAcademyStipend;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.CorruptedHulls;
import mllhild.corruptedneuko.CorruptedRules;
import mllhild.corruptedneuko.nexus.CorruptedFaction;
import mllhild.corruptedneuko.progression.CoreInterfaceAbility;
import mllhild.corruptedneuko.uaf.Neukos;

/** Everything that is specific to a save made with the corrupted core start. */
public final class CorruptedStart {

	private static final Logger log = Global.getLogger(CorruptedStart.class);

	private static final String START_KEY = "$cncs_start";
	private static final String INTRO_KEY = "$cncs_showIntro";
	private static final String RESPAWN_KEY = "$cncs_showRespawn";

	/** Well below the -0.5 where hostility ends, so one jump in relations cannot make a faction friendly. */
	private static final float BEST_RELATIONSHIP = -0.75f;

	private static final float WRECK_RADIUS = 150f;
	private static final float WRECK_DAYS = 60f;

	private CorruptedStart() {
	}

	/** Called while the new sector is being made. */
	static void markNewSave() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.set(START_KEY, true);
		memory.set(INTRO_KEY, true);
	}

	public static boolean isActive() {
		return Global.getSector().getMemoryWithoutUpdate().getBoolean(START_KEY);
	}

	/** Runs once, after every mod has finished setting up the new game. Nexerelin has placed the fleet by then. */
	public static void begin() {
		CampaignFleetAPI player = Global.getSector().getPlayerFleet();
		// A Neuko has two skills of its own instead.
		Global.getSector().getPlayerStats().setPoints(0);

		CorruptedRules.activate();
		makeEveryoneHostile();
		closeGalatiaQuests();
		closeGates(player.getCargo());
		Blueprints.begin();
		keepNeukoSkills();
		StartingFleet.damageAutomata(player);
		StartingFleet.restoreReadiness(player);
		SectorEntityToken battlefield = NeukoGrave.create();
		moveTo(player, battlefield);
		log.info("Started in the Abyss, at " + battlefield.getLocationInHyperspace());
	}

	/** Reassigning skills would take them away, so CorruptedFleetScript repeats this every day. */
	public static void keepNeukoSkills() {
		Neukos.installPlayerSkills(Global.getSector().getPlayerStats());
	}

	private static void moveTo(CampaignFleetAPI player, SectorEntityToken place) {
		StarSystemAPI system = (StarSystemAPI) place.getContainingLocation();
		player.getContainingLocation().removeEntity(player);
		system.addEntity(player);
		Global.getSector().setCurrentLocation(system);
		system.setEnteredByPlayer(true);
		player.setLocation(place.getLocation().x, place.getLocation().y);
		player.setVelocity(0f, 0f);
		turnOffTransponder(player);
	}

	private static void turnOffTransponder(CampaignFleetAPI player) {
		AbilityPlugin transponder = player.getAbility(Abilities.TRANSPONDER);
		if (transponder != null) transponder.deactivate();
	}

	private static boolean isExempt(FactionAPI faction) {
		return faction.isPlayerFaction() || faction.isNeutralFaction() || CorruptedFaction.ID.equals(faction.getId());
	}

	/** Nexerelin's diplomacy can improve relations, so CorruptedFleetScript repeats this every day. */
	public static void makeEveryoneHostile() {
		for (FactionAPI faction : Global.getSector().getAllFactions()) {
			if (isExempt(faction)) continue;
			if (faction.getRelationship(Factions.PLAYER) > BEST_RELATIONSHIP) {
				faction.setRelationship(Factions.PLAYER, BEST_RELATIONSHIP);
			}
		}
	}

	/** Names of factions that are not hostile to the player. Should be empty in this start. */
	public static List<String> getFactionsNotHostile() {
		List<String> names = new ArrayList<String>();
		for (FactionAPI faction : Global.getSector().getAllFactions()) {
			if (isExempt(faction)) continue;
			if (!faction.isHostileTo(Factions.PLAYER)) names.add(faction.getDisplayName());
		}
		return names;
	}

	/** Marks the invitations to the Galatia Academy quests as already used, and ends its missions and monthly payment. */
	private static void closeGalatiaQuests() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.set("$interactedWithGABarEvent", true);
		memory.set("$gaIntro2found", true);
		memory.set("$gaDHO_didInvite", true);

		for (GalatianAcademyStipend stipend : new ArrayList<GalatianAcademyStipend>(
				Global.getSector().getListenerManager().getListeners(GalatianAcademyStipend.class))) {
			Global.getSector().getListenerManager().removeListener(stipend);
		}
		memory.unset("$playerReceivingGAStipend");

		// Skipping only one of the two middle quests in Nexerelin starts the other one.
		for (IntelInfoPlugin intel : new ArrayList<IntelInfoPlugin>(
				Global.getSector().getIntelManager().getIntel())) {
			if (!(intel instanceof GABaseMission)) continue;
			((GABaseMission) intel).abort();
			((GABaseMission) intel).endImmediately();
		}
	}

	/** Nexerelin opens the gates in random sectors and when "At the Gates" is skipped. */
	private static void closeGates(CargoAPI cargo) {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.unset(GateEntityPlugin.CAN_SCAN_GATES);
		memory.unset(GateEntityPlugin.GATES_ACTIVE);

		SpecialItemData janus = new SpecialItemData(Items.JANUS, null);
		cargo.removeItems(CargoItemType.SPECIAL, janus, cargo.getQuantity(CargoItemType.SPECIAL, janus));
	}

	/** For the console: shows both stories again. */
	public static void replayStories() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		memory.set(INTRO_KEY, true);
		memory.set(RESPAWN_KEY, true);
	}

	/** Shows the intro or respawn story once the game can open a dialog. */
	public static void showPendingStory() {
		MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();
		if (memory.getBoolean(INTRO_KEY)) {
			show(new IntroDialog(), INTRO_KEY);
		} else if (memory.getBoolean(RESPAWN_KEY)) {
			show(new RespawnDialog(), RESPAWN_KEY);
		}
	}

	private static void show(InteractionDialogPlugin story, String pendingKey) {
		CampaignUIAPI ui = Global.getSector().getCampaignUI();
		if (ui.isShowingDialog() || ui.isShowingMenu()) return;
		if (ui.showInteractionDialog(story, Global.getSector().getPlayerFleet())) {
			Global.getSector().getMemoryWithoutUpdate().unset(pendingKey);
		}
	}

	/** After a total loss the game hands out a crewed human ship near a port. Swaps it for the starting fleet. */
	public static void replaceHumanRespawn(CampaignFleetAPI fleet) {
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			if (CorruptedHulls.isCorrupted(member)) return;
		}
		StartingFleet.replace(fleet);
		CoreInterfaceAbility.grant(fleet);
		turnOffTransponder(fleet);
		if (!fleet.isInHyperspace()) addSalvagerWreck(fleet);
		Global.getSector().getMemoryWithoutUpdate().set(RESPAWN_KEY, true);
		log.info("Replaced the respawn fleet with the starting fleet");
	}

	private static void addSalvagerWreck(CampaignFleetAPI fleet) {
		DebrisFieldParams params = new DebrisFieldParams(WRECK_RADIUS, 1f, WRECK_DAYS, WRECK_DAYS / 2f);
		params.source = DebrisFieldSource.BATTLE;
		SectorEntityToken debris = Misc.addDebrisField(fleet.getContainingLocation(), params, null);
		debris.setLocation(fleet.getLocation().x, fleet.getLocation().y);
		// Already in plain sight, so there is nothing to discover.
		debris.setDiscoverable(null);
		debris.setSensorProfile(null);
	}
}
