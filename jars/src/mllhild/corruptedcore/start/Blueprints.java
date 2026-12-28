package mllhild.corruptedcore.start;

import java.util.ArrayList;
import java.util.Collection;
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

import mllhild.corruptedcore.CorruptedHulls;
import mllhild.corruptedcore.uaf.Neukos;

/**
 * What the player can build. A corrupted core does not know how to build human ships until it learns them from
 * blueprints, and a corrupted Neuko does not know the Remnants' designs until it takes them from a Nexus.
 */
public final class Blueprints {

	private static final String SHIPS_KEY = "cacs_forgottenShips";
	private static final String WEAPONS_KEY = "cacs_forgottenWeapons";
	private static final String FIGHTERS_KEY = "cacs_forgottenFighters";

	private Blueprints() {
	}

	/** Called once, when a new game begins. */
	static void begin(Origin origin) {
		FactionAPI player = Global.getSector().getPlayerFaction();
		forget(SHIPS_KEY, player.getKnownShips());
		if (origin == Origin.NEUKO) {
			forget(WEAPONS_KEY, player.getKnownWeapons());
			forget(FIGHTERS_KEY, player.getKnownFighters());
		}
		removeForgotten();
		if (origin == Origin.NEUKO) {
			learnAutomata();
		} else {
			learnShips(CorruptedHulls.getProductionHullIds());
		}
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

	private static void learnShips(Collection<String> ids) {
		for (String id : ids) {
			Global.getSector().getPlayerFaction().addKnownShip(id, false);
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

	/** Empty in saves where nothing of the kind was forgotten. */
	@SuppressWarnings("unchecked")
	private static Set<String> getForgotten(String key) {
		Set<String> forgotten = (Set<String>) Global.getSector().getPersistentData().get(key);
		return forgotten == null ? new HashSet<String>() : forgotten;
	}

	/**
	 * Call after the player has destroyed a Remnant Nexus. A damaged one only remembers how to build the small ships.
	 * Returns true if the player learned a ship. The first start knows all of them from the beginning.
	 */
	public static boolean learnFromNexus(boolean damaged) {
		if (CorruptedStart.getOrigin() != Origin.NEUKO) return false;
		List<String> ships = new ArrayList<String>();
		for (String id : CorruptedHulls.getProductionHullIds()) {
			HullSize size = Global.getSettings().getHullSpec(id).getHullSize();
			if (!damaged || size == HullSize.FRIGATE || size == HullSize.DESTROYER) ships.add(id);
		}
		ships.removeAll(Global.getSector().getPlayerFaction().getKnownShips());
		if (ships.isEmpty()) return false;

		learnShips(ships);
		FactionAPI player = Global.getSector().getPlayerFaction();
		for (String id : getRemnantWeapons()) {
			player.addKnownWeapon(id, false);
		}
		for (String id : getRemnantFighters()) {
			player.addKnownFighter(id, false);
		}
		return true;
	}

	/** The weapons that a Nexus which knows the Remnants' designs can build. */
	public static List<String> getRemnantWeapons() {
		List<String> weapons = new ArrayList<String>();
		for (String id : getRemnants().getKnownWeapons()) {
			WeaponSpecAPI spec = Global.getSettings().getWeaponSpec(id);
			if (!spec.hasTag(Tags.RESTRICTED) && !spec.getAIHints().contains(AIHints.SYSTEM)) weapons.add(id);
		}
		return weapons;
	}

	public static Set<String> getRemnantFighters() {
		return getRemnants().getKnownFighters();
	}

	private static FactionAPI getRemnants() {
		return Global.getSector().getFaction(Factions.REMNANTS);
	}
}
