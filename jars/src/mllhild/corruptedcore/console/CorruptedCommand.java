package mllhild.corruptedcore.console;

import java.util.Locale;

import org.lazywizard.console.BaseCommand;
import org.lazywizard.console.CommonStrings;
import org.lazywizard.console.Console;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldParams;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldSource;
import com.fs.starfarer.api.util.Misc;

import data.scripts.crewReplacer_Main;
import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.CorruptedHulls;
import mllhild.corruptedcore.CorruptedRules;
import mllhild.corruptedcore.Drones;
import mllhild.corruptedcore.RemnantHunters;
import mllhild.corruptedcore.start.CorruptedStart;

/** Test tools for the prototype. See data/console/commands.csv for the help text. */
public class CorruptedCommand implements BaseCommand {

	private static final String[] TEST_SHIPS = {"glimmer_Assault", "fulgent_Assault", "brilliant_Standard"};
	private static final int TEST_SKILL_POINTS = 4;

	@Override
	public CommandResult runCommand(String args, CommandContext context) {
		if (!context.isInCampaign()) {
			Console.showMessage(CommonStrings.ERROR_CAMPAIGN_ONLY);
			return CommandResult.WRONG_CONTEXT;
		}

		String[] parts = args.trim().toLowerCase(Locale.ROOT).split("\\s+");
		if ("setup".equals(parts[0])) return setup();
		if ("core".equals(parts[0]) && parts.length == 2) return core(parts[1]);
		if ("salvage".equals(parts[0])) return salvage();
		if ("remnants".equals(parts[0])) return remnants();
		if ("status".equals(parts[0])) return status();
		if ("off".equals(parts[0])) return off();
		return CommandResult.BAD_SYNTAX;
	}

	private CommandResult setup() {
		if (CorruptedRules.isActive()) {
			Console.showMessage("The corrupted core rules are already on in this save.");
			return CommandResult.ERROR;
		}
		CorruptedRules.activate();

		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		for (String variant : TEST_SHIPS) {
			FleetMemberAPI member = fleet.getFleetData().addFleetMember(variant);
			CorruptedHulls.corrupt(member);
			member.getRepairTracker().setCR(0.7f);
		}

		CargoAPI cargo = fleet.getCargo();
		cargo.addCommodity(Drones.WORK_DRONE, 40);
		cargo.addCommodity(Drones.MARINE_DRONE, 100);
		cargo.addCommodity(Commodities.ALPHA_CORE, 1);
		cargo.addCommodity(Commodities.BETA_CORE, 1);
		cargo.addCommodity(Commodities.GAMMA_CORE, 1);
		Global.getSector().getPlayerStats().addPoints(TEST_SKILL_POINTS);

		Console.showMessage("Corrupted core rules are on. Added 3 corrupted ships, 3 AI cores, 40 work drones, "
				+ "100 marine drones and " + TEST_SKILL_POINTS + " skill points.");
		return CommandResult.SUCCESS;
	}

	private CommandResult core(String type) {
		String coreId = type + "_core";
		if (!Commodities.ALPHA_CORE.equals(coreId) && !Commodities.BETA_CORE.equals(coreId)
				&& !Commodities.GAMMA_CORE.equals(coreId)) {
			return CommandResult.BAD_SYNTAX;
		}
		if (!CorruptedRules.isActive()) return rulesAreOff();

		PersonAPI officer = CoreOfficers.corruptFromCargo(coreId);
		if (officer == null) {
			Console.showMessage("You have no " + type + " core in your cargo.");
			return CommandResult.ERROR;
		}
		Console.showMessage(officer.getNameString() + " (level " + officer.getStats().getLevel()
				+ ") is now an officer. Assign it on the fleet screen.");
		return CommandResult.SUCCESS;
	}

	private CommandResult salvage() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (fleet.isInHyperspace()) return enterASystem();
		LocationAPI location = fleet.getContainingLocation();

		SectorEntityToken station = BaseThemeGenerator.addSalvageEntity(
				location, Entities.STATION_MINING, Factions.NEUTRAL);
		station.setLocation(fleet.getLocation().x + 500f, fleet.getLocation().y);
		station.setDiscoverable(null);
		station.setSensorProfile(null);

		DebrisFieldParams params = new DebrisFieldParams(200f, 1f, 30f, 0f);
		params.source = DebrisFieldSource.SALVAGE;
		params.baseSalvageXP = 1000;
		SectorEntityToken debris = Misc.addDebrisField(location, params, null);
		debris.setLocation(fleet.getLocation().x - 700f, fleet.getLocation().y);
		debris.setDiscoverable(null);
		debris.setSensorProfile(null);

		Console.showMessage("Placed a derelict mining station to your right and a debris field to your left.");
		return CommandResult.SUCCESS;
	}

	private CommandResult remnants() {
		CampaignFleetAPI player = Global.getSector().getPlayerFleet();
		if (player.isInHyperspace()) return enterASystem();

		CampaignFleetAPI fleet = RemnantHunters.spawn(player, 15f, 0f, 800f, null);
		if (fleet == null) {
			Console.showMessage("The game could not create a Remnant fleet.");
			return CommandResult.ERROR;
		}
		Console.showMessage("Spawned a Remnant fleet with " + fleet.getFleetData().getNumMembers() + " ships above you.");
		return CommandResult.SUCCESS;
	}

	private CommandResult status() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		StringBuilder out = new StringBuilder();
		out.append("Game ").append(Global.getSettings().getVersionString());
		out.append("\nRules on: ").append(CorruptedRules.isActive());
		out.append("\nCorrupted core start: ").append(CorruptedStart.isActive())
				.append(", location: ").append(fleet.getContainingLocation().getName())
				.append(", factions not hostile: ").append(CorruptedStart.getFactionsNotHostile());

		out.append("\n\nShips:");
		for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
			PersonAPI captain = member.getCaptain();
			boolean noCaptain = captain == null || captain.isDefault();
			out.append("\n  ").append(member.getShipName()).append(" (").append(member.getHullId()).append(")")
					.append(member.isFlagship() ? " FLAGSHIP" : "")
					.append(", corrupted: ").append(CorruptedHulls.isCorrupted(member))
					.append(", automated: ").append(Misc.isAutomated(member))
					.append(", crew: ").append((int) member.getMinCrew()).append("-").append((int) member.getMaxCrew())
					.append(", CR: ").append(Math.round(member.getRepairTracker().getCR() * 100f)).append("%")
					.append(", captain: ").append(noCaptain ? "none" : captain.getNameString());
		}

		out.append("\n\nOfficers (limit ").append(stats.getOfficerNumber().getModifiedInt()).append("):");
		for (OfficerDataAPI data : fleet.getFleetData().getOfficersCopy()) {
			PersonAPI person = data.getPerson();
			out.append("\n  ").append(person.getNameString())
					.append(", level ").append(person.getStats().getLevel())
					.append(", corrupted core: ").append(CoreOfficers.isCorruptedCore(person))
					.append(", salary: ").append((int) Misc.getOfficerSalary(person, false));
		}

		out.append("\n\nCrew Replacer strength:");
		appendJobs(out, Drones.WORK_JOBS, fleet);
		appendJobs(out, Drones.MARINE_JOBS, fleet);

		out.append("\n\nLevel ").append(stats.getLevel()).append(", XP ").append(stats.getXP())
				.append(", skill points ").append(stats.getPoints())
				.append(", combat XP multiplier ").append(Global.getSettings().getFloat("xpGainMult"))
				.append(", max level ").append(Global.getSettings().getInt("playerMaxLevel"));
		out.append("\nVisible skill trees: ").append(CorruptedRules.getVisibleAptitudes());

		Console.showMessage(out.toString());
		return CommandResult.SUCCESS;
	}

	private void appendJobs(StringBuilder out, String[] jobs, CampaignFleetAPI fleet) {
		for (String job : jobs) {
			out.append("\n  ").append(job).append(": ")
					.append((int) crewReplacer_Main.getJob(job).getAvailableCrewPower(fleet));
		}
	}

	private CommandResult off() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		CorruptedRules.deactivate();
		Console.showMessage("Normal rules are back. Your corrupted ships, core officers and drones stay in the save.");
		return CommandResult.SUCCESS;
	}

	private CommandResult rulesAreOff() {
		Console.showMessage("The corrupted core rules are off. Run 'corrupted setup' first.");
		return CommandResult.ERROR;
	}

	private CommandResult enterASystem() {
		Console.showMessage("Enter a star system first.");
		return CommandResult.ERROR;
	}
}
