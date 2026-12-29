package mllhild.corruptedneuko;

import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.AICoreOfficerPlugin;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedneuko.uaf.Aer1a;
import mllhild.corruptedneuko.uaf.Neukos;

/** Turns AI cores into officers that the game's own officer screen can assign to corrupted ships. */
public final class CoreOfficers {

	/** Holds the core's commodity id. The person's own AI core id stays empty, see {@link #create}. */
	private static final String CORE_KEY = "$cncs_coreId";

	private CoreOfficers() {
	}

	public static boolean isCorruptedCore(PersonAPI person) {
		return person != null && person.getMemoryWithoutUpdate().contains(CORE_KEY);
	}

	/** Returns the commodity id of the core this officer was made from, or null if they are no corrupted core. */
	public static String getCoreId(PersonAPI person) {
		return isCorruptedCore(person) ? person.getMemoryWithoutUpdate().getString(CORE_KEY) : null;
	}

	public static boolean canCommandCorruptedShip(PersonAPI person) {
		return person == null || person.isDefault() || person.isPlayer() || isCorruptedCore(person);
	}

	/** Takes one core from the player's cargo and adds it as an officer. Returns null if there is none. */
	public static PersonAPI corruptFromCargo(String coreId) {
		CampaignFleetAPI fleet = Global.getSector().getPlayerFleet();
		if (fleet.getCargo().getCommodityQuantity(coreId) < 1f) return null;

		PersonAPI officer = create(coreId);
		if (officer == null) return null;
		fleet.getCargo().removeCommodity(coreId, 1f);
		fleet.getFleetData().addOfficer(officer);
		return officer;
	}

	/** Adds a corrupted core as an officer without taking a core from cargo. */
	public static void add(String coreId) {
		PersonAPI officer = create(coreId);
		if (officer != null) Global.getSector().getPlayerFleet().getFleetData().addOfficer(officer);
	}

	/** Returns an officer made from this kind of core, if possible one without a ship. Null if there is none. */
	public static PersonAPI find(String coreId) {
		PersonAPI found = null;
		for (OfficerDataAPI data : Global.getSector().getPlayerFleet().getFleetData().getOfficersCopy()) {
			PersonAPI person = data.getPerson();
			if (!coreId.equals(getCoreId(person))) continue;
			if (getShip(person) == null) return person;
			if (found == null) found = person;
		}
		return found;
	}

	/** Returns the ship this officer commands, or null. */
	public static FleetMemberAPI getShip(PersonAPI officer) {
		return Global.getSector().getPlayerFleet().getFleetData().getMemberWithCaptain(officer);
	}

	/** Takes one officer made from this kind of core out of the fleet. Check with {@link #find} first. */
	public static void spend(String coreId) {
		PersonAPI officer = find(coreId);
		FleetMemberAPI ship = getShip(officer);
		if (ship != null) ship.setCaptain(null);
		Global.getSector().getPlayerFleet().getFleetData().removeOfficer(officer);
	}

	private static PersonAPI create(String coreId) {
		PersonAPI person = Aer1a.CORE.equals(coreId) ? Neukos.createAer1a() : createOrdinary(coreId);
		if (person == null) return null;

		person.getMemoryWithoutUpdate().set(CORE_KEY, coreId);
		person.getMemoryWithoutUpdate().set(MemFlags.OFFICER_MAX_LEVEL, person.getStats().getLevel());
		if (Neukos.isNeuko(coreId)) Neukos.installFirstSkills(person);
		if (!Commodities.OMEGA_CORE.equals(coreId)) {
			person.setPortraitSprite(Global.getSettings().getSpriteName("cncs_portraits", coreId));
		}
		return person;
	}

	private static PersonAPI createOrdinary(String coreId) {
		AICoreOfficerPlugin plugin = Misc.getAICoreOfficerPlugin(coreId);
		if (plugin == null) return null;

		PersonAPI person = plugin.createPerson(coreId, Factions.PLAYER, new Random());
		// The officer screen moves anyone with an AI core id back to cargo as an item when they are
		// unassigned, which would duplicate the core. Without the id they behave like any officer.
		person.setAICoreId(null);
		String coreName = Global.getSettings().getCommoditySpec(coreId).getName();
		person.setName(new FullName("Corrupted", coreName, Gender.ANY));
		return person;
	}

	/** Removes a captain who may not command this ship. An ordinary AI core goes back to cargo. */
	public static void removeCaptain(FleetMemberAPI member) {
		PersonAPI captain = member.getCaptain();
		if (captain.isAICore()) {
			Global.getSector().getPlayerFleet().getCargo().addCommodity(captain.getAICoreId(), 1f);
		}
		member.setCaptain(null);
	}
}
