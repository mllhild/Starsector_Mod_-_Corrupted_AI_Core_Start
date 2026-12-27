package mllhild.corruptedcore;

import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.AICoreOfficerPlugin;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.util.Misc;

/** Turns AI cores into officers that the game's own officer screen can assign to corrupted ships. */
public final class CoreOfficers {

	/** Holds the core's commodity id. The person's own AI core id stays empty, see {@link #create}. */
	private static final String CORE_KEY = "$cacs_coreId";

	private CoreOfficers() {
	}

	public static boolean isCorruptedCore(PersonAPI person) {
		return person != null && person.getMemoryWithoutUpdate().contains(CORE_KEY);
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

	private static PersonAPI create(String coreId) {
		AICoreOfficerPlugin plugin = Misc.getAICoreOfficerPlugin(coreId);
		if (plugin == null) return null;

		PersonAPI person = plugin.createPerson(coreId, Factions.PLAYER, new Random());
		// The officer screen moves anyone with an AI core id back to cargo as an item when they are
		// unassigned, which would duplicate the core. Without the id they behave like any officer.
		person.setAICoreId(null);
		person.getMemoryWithoutUpdate().set(CORE_KEY, coreId);
		person.getMemoryWithoutUpdate().set(MemFlags.OFFICER_MAX_LEVEL, person.getStats().getLevel());

		String coreName = Global.getSettings().getCommoditySpec(coreId).getName();
		person.setName(new FullName("Corrupted", coreName, Gender.ANY));
		String portrait = getPortraitKey(coreId);
		if (portrait != null) {
			person.setPortraitSprite(Global.getSettings().getSpriteName("cacs_portraits", portrait));
		}
		return person;
	}

	private static String getPortraitKey(String coreId) {
		if (Commodities.ALPHA_CORE.equals(coreId)) return "alpha";
		if (Commodities.BETA_CORE.equals(coreId)) return "beta";
		if (Commodities.GAMMA_CORE.equals(coreId)) return "gamma";
		return null;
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
