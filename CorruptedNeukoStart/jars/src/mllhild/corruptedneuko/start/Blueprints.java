package mllhild.corruptedneuko.start;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.WeaponAPI.AIHints;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.loading.FighterWingSpecAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;

import mllhild.corruptedneuko.CorruptedHulls;
import mllhild.corruptedneuko.uaf.Neukos;

/**
 * What the player can build. A corrupted Neuko only knows the Automata of the UAF. It learns human designs from blueprints,
 * and the Remnants' designs from a destroyed Nexus.
 */
public final class Blueprints {

	private static final String SHIPS_KEY = "cncs_forgottenShips";
	private static final String WEAPONS_KEY = "cncs_forgottenWeapons";
	private static final String FIGHTERS_KEY = "cncs_forgottenFighters";

	private Blueprints() {
	}

	/** Called once, when a new game begins. */
	static void begin() {
		FactionAPI player = Global.getSector().getPlayerFaction();
		forget(SHIPS_KEY, player.getKnownShips());
		forget(WEAPONS_KEY, player.getKnownWeapons());
		forget(FIGHTERS_KEY, player.getKnownFighters());
		removeForgotten();
		learnAutomata();
	}

	private static void forget(String key, Set<String> known) {
		Global.getSector().getPersistentData().put(key, new HashSet<String>(known));
	}

	/** The same as the UAF's "Auroran Automata Blueprint Package". The rare ones have a package of their own. */
	private static void learnAutomata() {
		FactionAPI player = Global.getSector().getPlayerFaction();
		for (ShipHullSpecAPI hull : Global.getSettings().getAllShipHullSpecs()) {
			// Damaged versions have the same tags.
			if (hull.hasTag(Neukos.AUTOMATA_BLUEPRINT) && !hull.isDHull()) player.addKnownShip(hull.getHullId(), false);
		}
		for (WeaponSpecAPI weapon : Global.getSettings().getAllWeaponSpecs()) {
			if (weapon.hasTag(Neukos.AUTOMATA_BLUEPRINT)) player.addKnownWeapon(weapon.getWeaponId(), false);
		}
		for (FighterWingSpecAPI fighter : Global.getSettings().getAllFighterWingSpecs()) {
			if (fighter.hasTag(Neukos.AUTOMATA_BLUEPRINT)) player.addKnownFighter(fighter.getId(), false);
		}
	}

	/** Call on every load, because the game gives the player everything in its faction file again each time. */
	public static void removeForgotten() {
		FactionAPI player = Global.getSector().getPlayerFaction();
		for (String id : getForgotten(SHIPS_KEY)) {
			player.removeKnownShip(id);
			player.removePriorityShip(id);
		}
		for (String id : getForgotten(WEAPONS_KEY)) {
			player.removeKnownWeapon(id);
			player.removePriorityWeapon(id);
		}
		for (String id : getForgotten(FIGHTERS_KEY)) {
			player.removeKnownFighter(id);
			player.removePriorityFighter(id);
		}
	}

	/** Call before every save, so that what the player has learned since then is kept on the next load. */
	public static void keepLearned() {
		FactionAPI player = Global.getSector().getPlayerFaction();
		getForgotten(SHIPS_KEY).removeAll(new ArrayList<String>(player.getKnownShips()));
		getForgotten(WEAPONS_KEY).removeAll(new ArrayList<String>(player.getKnownWeapons()));
		getForgotten(FIGHTERS_KEY).removeAll(new ArrayList<String>(player.getKnownFighters()));
	}

	@SuppressWarnings("unchecked")
	private static Set<String> getForgotten(String key) {
		Set<String> forgotten = (Set<String>) Global.getSector().getPersistentData().get(key);
		// Other saves have none, and keepLearned runs in them too.
		return forgotten == null ? new HashSet<String>() : forgotten;
	}

	/**
	 * Call after the player has destroyed a Remnant Nexus. A damaged one only remembers how to build the small ships.
	 * Returns true if the player learned a ship.
	 */
	public static boolean learnFromNexus(boolean damaged) {
		List<String> ships = new ArrayList<String>();
		for (String id : CorruptedHulls.getProductionHullIds()) {
			HullSize size = Global.getSettings().getHullSpec(id).getHullSize();
			if (!damaged || size == HullSize.FRIGATE || size == HullSize.DESTROYER) ships.add(id);
		}
		ships.removeAll(Global.getSector().getPlayerFaction().getKnownShips());
		if (ships.isEmpty()) return false;

		FactionAPI player = Global.getSector().getPlayerFaction();
		for (String id : ships) {
			player.addKnownShip(id, false);
		}
		for (String id : getRemnantWeapons()) {
			player.addKnownWeapon(id, false);
		}
		for (String id : getRemnants().getKnownFighters()) {
			player.addKnownFighter(id, false);
		}
		return true;
	}

	private static List<String> getRemnantWeapons() {
		List<String> weapons = new ArrayList<String>();
		for (String id : getRemnants().getKnownWeapons()) {
			WeaponSpecAPI spec = Global.getSettings().getWeaponSpec(id);
			if (!spec.hasTag(Tags.RESTRICTED) && !spec.getAIHints().contains(AIHints.SYSTEM)) weapons.add(id);
		}
		return weapons;
	}

	private static FactionAPI getRemnants() {
		return Global.getSector().getFaction(Factions.REMNANTS);
	}
}
