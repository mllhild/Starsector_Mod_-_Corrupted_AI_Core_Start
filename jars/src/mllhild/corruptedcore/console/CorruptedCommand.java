package mllhild.corruptedcore.console;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;

import org.lazywizard.console.BaseCommand;
import org.lazywizard.console.CommonStrings;
import org.lazywizard.console.Console;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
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
import exerelin.campaign.InvasionRound;
import exerelin.campaign.intel.groundbattle.GroundBattleRoundResolve;
import exerelin.utilities.NexUtilsMarket;
import mllhild.corruptedcore.AutomatedPoints;
import mllhild.corruptedcore.CoreOfficers;
import mllhild.corruptedcore.CorruptedHulls;
import mllhild.corruptedcore.CorruptedRules;
import mllhild.corruptedcore.Drones;
import mllhild.corruptedcore.RemnantHunters;
import mllhild.corruptedcore.nexus.CorruptedNexus;
import mllhild.corruptedcore.nexus.NexusConstruction;
import mllhild.corruptedcore.nexus.NexusEconomy;
import mllhild.corruptedcore.nexus.Nexuses;
import mllhild.corruptedcore.progression.CoreProgression;
import mllhild.corruptedcore.start.Blueprints;
import mllhild.corruptedcore.start.CorruptedStart;
import mllhild.corruptedcore.start.Origin;
import mllhild.corruptedcore.threats.Gates;
import mllhild.corruptedcore.threats.NexusAttacks;
import mllhild.corruptedcore.threats.OmegaHunt;
import mllhild.corruptedcore.threats.OmegaHunters;
import mllhild.corruptedcore.uaf.Aer1a;
import mllhild.corruptedcore.uaf.Neukos;
import mllhild.corruptedcore.victory.Victory;
import mllhild.corruptedcore.voice.Deed;
import mllhild.corruptedcore.voice.MonologueDialog;
import mllhild.corruptedcore.voice.Texts;

/** Test tools. See data/console/commands.csv for the help text. */
public class CorruptedCommand implements BaseCommand {

	private static final String[] TEST_SHIPS = {"radiant_Standard", "rampart_Standard", "hammerhead_Balanced"};

	@Override
	public CommandResult runCommand(String args, CommandContext context) {
		if (!context.isInCampaign()) {
			Console.showMessage(CommonStrings.ERROR_CAMPAIGN_ONLY);
			return CommandResult.WRONG_CONTEXT;
		}

		String[] parts = args.trim().toLowerCase(Locale.ROOT).split("\\s+");
		if ("cores".equals(parts[0])) return cores();
		if ("neukos".equals(parts[0])) return neukos();
		if ("aer1a".equals(parts[0])) return aer1a();
		if ("ships".equals(parts[0])) return ships();
		if ("salvage".equals(parts[0])) return salvage();
		if ("remnants".equals(parts[0])) return remnants();
		if ("materials".equals(parts[0])) return materials();
		if ("month".equals(parts[0])) return month();
		if ("marines".equals(parts[0])) return marines();
		if ("conquer".equals(parts[0])) return conquer();
		if ("capital".equals(parts[0])) return capital();
		if ("shard".equals(parts[0])) return shard();
		if ("hunt".equals(parts[0])) return hunt();
		if ("attack".equals(parts[0])) return attack();
		if ("endgame".equals(parts[0])) return endgame();
		if ("blueprints".equals(parts[0])) return blueprints();
		if ("voice".equals(parts[0])) return voice();
		if ("status".equals(parts[0])) return status();
		return CommandResult.BAD_SYNTAX;
	}

	private CommandResult cores() {
		CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
		cargo.addCommodity(Commodities.GAMMA_CORE, 5);
		cargo.addCommodity(Commodities.BETA_CORE, 5);
		cargo.addCommodity(Commodities.ALPHA_CORE, 25);
		Console.showMessage("Added 5 gamma, 5 beta and 25 alpha cores. That is enough for level 20.");
		return CommandResult.SUCCESS;
	}

	private CommandResult neukos() {
		if (!Neukos.areAvailable()) return uafIsOff();
		for (String coreId : Neukos.CORES) {
			Global.getSector().getPlayerFleet().getCargo().addCommodity(coreId, 3);
		}
		Console.showMessage("Added 3 Neuko cores of each type.");
		return CommandResult.SUCCESS;
	}

	private CommandResult aer1a() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		if (!Neukos.areAvailable()) return uafIsOff();
		Texts.load();
		Console.showMessage(Aer1a.meet() ? "Close the console to talk to AER-1A, as if you had conquered Lunamun."
				: "You have already talked to AER-1A in this save. Load an older one to see it again.");
		return CommandResult.SUCCESS;
	}

	private CommandResult uafIsOff() {
		Console.showMessage("The United Aurora Federation mod is not turned on.");
		return CommandResult.ERROR;
	}

	private CommandResult ships() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		for (String variant : TEST_SHIPS) {
			FleetMemberAPI member = fleet.getFleetData().addFleetMember(variant);
			CorruptedHulls.corrupt(member);
			member.getRepairTracker().setCR(0.7f);
		}
		fleet.getCargo().addCommodity(Commodities.SUPPLIES, 100);
		Console.showMessage("Added a Radiant and a Rampart, which are corrupted, a crewed Hammerhead, which is not, and "
				+ "100 supplies.");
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

	/** Fills in what is missing, so that using this twice does not overload the fleet. */
	private CommandResult materials() {
		CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
		for (Map.Entry<String, Integer> item : NexusConstruction.BUILD.getMaterials().entrySet()) {
			float missing = item.getValue() - cargo.getCommodityQuantity(item.getKey());
			if (missing > 0f) cargo.addCommodity(item.getKey(), missing);
		}
		for (String coreId : new String[] {Commodities.BETA_CORE, Commodities.ALPHA_CORE}) {
			if (CoreOfficers.find(coreId) == null) CoreOfficers.add(coreId);
		}
		Console.showMessage("You now have the materials for a Corrupted Nexus, and a corrupted beta and alpha core as "
				+ "officers. Converting a station takes less.");
		return CommandResult.SUCCESS;
	}

	private CommandResult month() {
		if (Nexuses.getCount() == 0) {
			Console.showMessage("You have no Corrupted Nexus.");
			return CommandResult.ERROR;
		}
		int credits = Nexuses.getCount() * NexusEconomy.getIncomePerNexus();
		NexusEconomy.runMonth();
		Global.getSector().getPlayerFleet().getCargo().getCredits().add(credits);
		Console.showMessage("Your Nexuses made a month of goods, drones and production capacity, and "
				+ Misc.getDGSCredits(credits) + ".");
		return CommandResult.SUCCESS;
	}

	private CommandResult marines() {
		CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
		cargo.addCommodity(Drones.MARINE_DRONE, 400);
		cargo.addCommodity(Commodities.SUPPLIES, 200);
		Console.showMessage("Added 400 marine drones and 200 supplies.");
		return CommandResult.SUCCESS;
	}

	/** Skips the ground battle, but hands out the loot and the colony with the same calls as a won one. */
	private CommandResult conquer() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (fleet.isInHyperspace()) return enterASystem();
		MarketAPI nearest = null;
		for (MarketAPI market : Global.getSector().getEconomy().getMarkets(fleet.getContainingLocation())) {
			if (!NexUtilsMarket.canBeInvaded(market, true)) continue;
			if (nearest == null || Misc.getDistance(fleet, market.getPrimaryEntity())
					< Misc.getDistance(fleet, nearest.getPrimaryEntity())) {
				nearest = market;
			}
		}
		if (nearest == null) {
			Console.showMessage("There is no colony to conquer in this system.");
			return CommandResult.ERROR;
		}
		GroundBattleRoundResolve.lootMarket(nearest, 1f);
		InvasionRound.conquerMarket(nearest, Global.getSector().getPlayerFaction(), true);
		Console.showMessage("Conquered " + nearest.getName() + ". Close the console to see what happens to it.");
		return CommandResult.SUCCESS;
	}

	private CommandResult capital() {
		CampaignFleetAPI player = Global.getSector().getPlayerFleet();
		if (player.isInHyperspace()) return enterASystem();
		CampaignFleetAPI fleet = RemnantHunters.spawn(player, 15f, 0f, 800f, null);
		if (fleet == null) {
			Console.showMessage("The game could not create a Remnant fleet.");
			return CommandResult.ERROR;
		}
		FleetMemberAPI radiant = fleet.getFleetData().addFleetMember(TEST_SHIPS[0]);
		radiant.getRepairTracker().setCR(0.7f);
		Console.showMessage("Spawned a Remnant fleet with a Radiant above you.");
		return CommandResult.SUCCESS;
	}

	private CommandResult shard() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		CampaignFleetAPI player = Global.getSector().getPlayerFleet();
		if (player.isInHyperspace()) return enterASystem();
		OmegaHunters.spawnShard(player, 0f, 800f);
		Console.showMessage("Spawned an Omega shard above you.");
		return CommandResult.SUCCESS;
	}

	private CommandResult hunt() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		boolean sent = OmegaHunt.hurry();
		Console.showMessage(sent ? "An Omega fleet is hunting you."
				: "An Omega fleet is already hunting you, or the game could not create one.");
		return CommandResult.SUCCESS;
	}

	private CommandResult attack() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		Console.showMessage(NexusAttacks.hurry());
		return CommandResult.SUCCESS;
	}

	private CommandResult endgame() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		Victory.skipToEnd();
		Console.showMessage("Destroyed everything except the colony and the Remnant Nexus closest to you. The intel entry "
				+ "\"Silence the Sector\" shows where the colony is.");
		return CommandResult.SUCCESS;
	}

	/** The first time like a destroyed damaged Nexus, the second time like an intact one. */
	private CommandResult blueprints() {
		if (!CorruptedRules.isActive()) return rulesAreOff();
		if (Blueprints.learnFromNexus(true)) {
			Console.showMessage("Learned what a destroyed damaged Remnant Nexus teaches. Use this again for an intact one.");
		} else if (Blueprints.learnFromNexus(false)) {
			Console.showMessage("Learned what a destroyed intact Remnant Nexus teaches.");
		} else {
			Console.showMessage("There is nothing left to learn from a Remnant Nexus in this save.");
		}
		return CommandResult.SUCCESS;
	}

	private CommandResult voice() {
		if (!CorruptedStart.isActive()) return rulesAreOff();
		Texts.load();
		CorruptedStart.replayStories();
		int screens = 2;
		for (Deed deed : Deed.values()) {
			for (int number = 1; number <= deed.getMonologues(); number++) {
				MonologueDialog.showWhenFree(deed.getMonologue(number, "Testbed"),
						Collections.singletonList(deed + ", monologue " + number + " of " + deed.getMonologues()), "Next");
				screens++;
			}
		}
		Console.showMessage("Close the console to see " + screens + " screens, one after the other: the beginning, the "
				+ "respawn, and every monologue.");
		return CommandResult.SUCCESS;
	}

	private CommandResult status() {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		MutableCharacterStatsAPI stats = Global.getSector().getPlayerStats();
		StringBuilder out = new StringBuilder();
		out.append("Game ").append(Global.getSettings().getVersionString());
		out.append("\nRules on: ").append(CorruptedRules.isActive());
		out.append("\nCorrupted core start: ").append(CorruptedStart.isActive())
				.append(" (").append(CorruptedStart.getOrigin()).append(")")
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
					.append(", CR: ").append(Math.round(member.getRepairTracker().getCR() * 100f)).append("% of ")
					.append(Math.round(member.getRepairTracker().getMaxCR() * 100f)).append("%")
					.append(", ship points: ").append(CorruptedHulls.isCorrupted(member)
							? AutomatedPoints.getCost(member) : 0)
					.append(", captain: ").append(noCaptain ? "none" : captain.getNameString());
		}

		out.append("\nAutomated Ship Points: ").append(AutomatedPoints.getUsed(fleet.getFleetData())).append(" of ")
				.append(AutomatedPoints.getBudget());

		out.append("\n\nCorrupted Nexuses (production capacity ").append(Nexuses.getCapacity()).append("):");
		for (CorruptedNexus nexus : Nexuses.getAll()) {
			out.append("\n  ").append(nexus.getSystemName())
					.append(", ships in storage: ")
					.append(nexus.getStorage().getMothballedShips().getMembersListCopy().size())
					.append(", work drones: ")
					.append((int) nexus.getStorage().getCommodityQuantity(Drones.WORK_DRONE))
					.append(", marine drones: ")
					.append((int) nexus.getStorage().getCommodityQuantity(Drones.MARINE_DRONE))
					.append(", guard fleet limit: ").append(nexus.getGuardFleetLimit())
					.append(", station: ").append(nexus.getStation().getName())
					.append(", defense: ").append(Math.round(nexus.getDefenseStrength()))
					.append(", friendly: ").append(!nexus.getStation().getFaction().isHostileTo(Factions.PLAYER));
		}

		out.append("\n\nOmega hunt: ").append(OmegaHunt.describe());
		out.append("\nAttacks on Nexuses: ").append(NexusAttacks.describe());
		out.append("\nVictory: ").append(Victory.describe());
		out.append("\nGates open: ").append(Gates.areOpen());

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

		out.append("\n\nLevel ").append(stats.getLevel()).append(", core points ").append(CoreProgression.getPoints()).append(" of ")
				.append(CoreProgression.getPointsForNextLevel()).append(", XP ").append(stats.getXP())
				.append(", skill points ").append(stats.getPoints())
				.append(", story points ").append(stats.getStoryPoints())
				.append(", combat XP multiplier ").append(Global.getSettings().getFloat("xpGainMult"))
				.append(", max level ").append(Global.getSettings().getInt("playerMaxLevel"));
		if (CorruptedStart.getOrigin() == Origin.NEUKO) {
			out.append("\nHas the Neuko skills ").append(Neukos.getPlayerSkillNames()).append(": ")
					.append(Neukos.hasPlayerSkills(stats));
		}
		out.append("\nShip blueprints: ").append(Global.getSector().getPlayerFaction().getKnownShips());
		out.append("\nWeapon blueprints: ").append(Global.getSector().getPlayerFaction().getKnownWeapons().size());
		out.append(", fighter blueprints: ").append(Global.getSector().getPlayerFaction().getKnownFighters().size());
		out.append("\nUAF turned on: ").append(Neukos.areAvailable());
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

	private CommandResult rulesAreOff() {
		Console.showMessage("This save was not made with the corrupted AI core start.");
		return CommandResult.ERROR;
	}

	private CommandResult enterASystem() {
		Console.showMessage("Enter a star system first.");
		return CommandResult.ERROR;
	}
}
