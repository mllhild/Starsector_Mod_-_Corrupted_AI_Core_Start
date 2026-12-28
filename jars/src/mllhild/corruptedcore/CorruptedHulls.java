package mllhild.corruptedcore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.start.CorruptedStart;
import mllhild.corruptedcore.start.Origin;
import mllhild.corruptedcore.uaf.Neukos;

/** Swaps Remnant and derelict drone hulls for their corrupted versions, which are defined in data/hulls/skins. */
public final class CorruptedHulls {

	public static final String TRAIT = "cacs_corrupted";
	/** The hullmod that gives a crewed ship the same trait. */
	public static final String CONVERSION = "cacs_conversion";
	private static final String UNCONVERTED = "cacs_unconverted";
	private static final String PREFIX = "cacs_";

	private static final Set<String> REMNANT_HULLS = new HashSet<String>(Arrays.asList(
			"lumen", "glimmer", "fulgent", "scintilla", "brilliant", "apex", "nova", "radiant"));
	/** The old Domain drones that guard probes and survey ships. Nobody builds them any more. */
	private static final Set<String> DERELICT_HULLS = new HashSet<String>(Arrays.asList(
			"picket", "sentry", "defender", "warden", "berserker", "bastillon", "rampart"));

	private CorruptedHulls() {
	}

	public static boolean isCorrupted(FleetMemberAPI member) {
		return member.getVariant().hasHullMod(TRAIT) || member.getVariant().hasHullMod(CONVERSION);
	}

	/** The undamaged corrupted hulls that a Nexus can build. */
	public static List<String> getProductionHullIds() {
		List<String> ids = new ArrayList<String>();
		for (String hull : REMNANT_HULLS) {
			ids.add(PREFIX + hull);
		}
		return ids;
	}

	/** Returns the id of the corrupted version, or null if this hull has none. Damaged (D) hulls stay damaged. */
	static String getCorruptedHullId(String hullId) {
		boolean damaged = hullId.endsWith(Misc.D_HULL_SUFFIX);
		String base = damaged ? hullId.substring(0, hullId.length() - Misc.D_HULL_SUFFIX.length()) : hullId;
		if (!REMNANT_HULLS.contains(base) && !DERELICT_HULLS.contains(base)) return null;
		return PREFIX + base + (damaged ? Misc.D_HULL_SUFFIX : "");
	}

	/**
	 * Gives one of the UAF's Automata ships the trait. The UAF makes them automated while the game runs, unless they have
	 * its own hullmod against that. Returns true if the ship was changed.
	 */
	public static boolean corruptAutomata(FleetMemberAPI member) {
		if (isCorrupted(member) || !member.getHullId().startsWith(Neukos.AUTOMATA_HULL_PREFIX)) return false;
		ShipVariantAPI variant = member.getVariant().clone();
		variant.setSource(VariantSource.REFIT);
		variant.addPermaMod(Neukos.AUTOMATION_REMOVER);
		variant.addPermaMod(TRAIT);
		variant.removePermaMod(HullMods.AUTOMATED);
		variant.removePermaMod(UNCONVERTED);
		variant.removeTag(Tags.TAG_AUTOMATED_NO_PENALTY);
		member.setVariant(variant, false, true);
		return true;
	}

	/** Returns true if the ship was changed. */
	public static boolean corrupt(FleetMemberAPI member) {
		if (CorruptedStart.getOrigin() == Origin.NEUKO && corruptAutomata(member)) return true;
		String id = getCorruptedHullId(member.getHullId());
		boolean leftover = isCorrupted(member) && member.getVariant().hasHullMod(HullMods.AUTOMATED);
		if (id == null && !leftover) return false;

		ShipVariantAPI variant = member.getVariant().clone();
		variant.setSource(VariantSource.REFIT);
		if (id != null) variant.setHullSpecAPI(Global.getSettings().getHullSpec(id));
		// Changing the hull adds the new hull's built-in mods but keeps the old ones as ordinary mods.
		variant.removePermaMod(HullMods.AUTOMATED);
		member.setVariant(variant, false, true);
		return true;
	}

	/** Marks crewed ships so that they can't be deployed, and unmarks them once they are converted. */
	static void markUnconverted(FleetMemberAPI member) {
		// Automated ships of other kinds already have the base game's own penalty.
		boolean unconverted = !isCorrupted(member) && !Misc.isAutomated(member);
		if (unconverted == member.getVariant().hasHullMod(UNCONVERTED)) return;

		ShipVariantAPI variant = member.getVariant().clone();
		variant.setSource(VariantSource.REFIT);
		if (unconverted) {
			variant.addPermaMod(UNCONVERTED);
		} else {
			variant.removePermaMod(UNCONVERTED);
		}
		member.setVariant(variant, false, true);
	}
}
