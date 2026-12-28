package mllhild.corruptedcore.start;

import java.util.Random;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.JumpPointAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin.DerelictShipData;
import com.fs.starfarer.api.impl.campaign.enc.AbyssalRogueStellarObjectEPEC;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Planets;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator.StarSystemType;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.PerShipData;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.ShipCondition;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldParams;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldSource;
import com.fs.starfarer.api.impl.campaign.world.GateHaulerLocation;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.uaf.Neukos;

/**
 * The system without a star, deep in the Abyss, where the Shrouded Dwellers destroyed the Neuko fleet. Made like the
 * base game's own hidden systems, such as the one of the Nameless Rock.
 */
final class NeukoGrave {

	private static final String[] WRECKS = {"uaf_ai_akatsuzuma_standard", "uaf_ai_minoria_patrol",
			"uaf_ai_vachasya_standard", "uaf_ai_vaharagiri_standard", "uaf_ai_nakiha_standard"};

	private static final float PLANET_RADIUS = 120f;
	private static final float EXIT_DISTANCE = 4000f;
	/** The player starts in the middle of the wrecks. */
	private static final float WRECKS_DISTANCE = 1500f;
	private static final float WRECKS_SPREAD = 500f;
	private static final float ORBIT_DAYS = 400f;

	private static final float DEBRIS_RADIUS = 300f;
	private static final float FOREVER = 1000000f;

	private NeukoGrave() {
	}

	/** Returns the middle of the wrecks. */
	static SectorEntityToken create() {
		StarSystemAPI system = Global.getSector().createStarSystem("Deep Space");
		// Without this the name would end in "Star System".
		system.setName("Deep Space");
		system.setOptionalUniqueId("cacs_neuko_grave");
		system.setType(StarSystemType.DEEP_SPACE);
		system.addTag(Tags.THEME_HIDDEN);
		system.addTag(Tags.THEME_SPECIAL);
		system.addTag(Tags.SYSTEM_ABYSSAL);
		system.setBackgroundTextureFilename("graphics/backgrounds/background5.jpg");
		system.getLocation().set(Global.getSettings().getFloat("cacs_neukoStartX"),
				Global.getSettings().getFloat("cacs_neukoStartY"));

		SectorEntityToken center = system.initNonStarCenter();
		system.setLightColor(GateHaulerLocation.ABYSS_AMBIENT_LIGHT_COLOR);
		center.addTag(Tags.AMBIENT_LS);
		addPlanet(system);

		Random random = new Random();
		float angle = random.nextFloat() * 360f;
		SectorEntityToken battlefield = system.createToken(0f, 0f);
		system.addEntity(battlefield);
		battlefield.setCircularOrbit(center, angle, WRECKS_DISTANCE, ORBIT_DAYS);
		battlefield.getOrbit().updateLocation();
		addWrecks(system, battlefield, random);
		addExit(system, center, angle + 180f);
		return battlefield;
	}

	private static void addPlanet(StarSystemAPI system) {
		PlanetAPI planet = system.addPlanet("cacs_neuko_grave_planet", null,
				Misc.genEntityCatalogId(Misc.CatalogEntryType.PLANET), Planets.BARREN, 0f, PLANET_RADIUS, 0f, 0f);
		planet.setDescriptionIdOverride("barren_deep_space");
		planet.getMarket().addCondition(Conditions.NO_ATMOSPHERE);
		planet.getMarket().addCondition(Conditions.VERY_COLD);
		planet.getMarket().addCondition(Conditions.DARK);
		planet.getMarket().addCondition(Conditions.ORE_SPARSE);
		planet.setOrbit(null);
		planet.setLocation(0f, 0f);
	}

	private static void addWrecks(StarSystemAPI system, SectorEntityToken battlefield, Random random) {
		for (int i = 0; i < WRECKS.length; i++) {
			PerShipData ship = new PerShipData(WRECKS[i], ShipCondition.WRECKED, Neukos.AUTOMATA_FACTION, 0f);
			SectorEntityToken wreck = BaseThemeGenerator.addSalvageEntity(random, system, Entities.WRECK,
					Factions.NEUTRAL, new DerelictShipData(ship, false));
			placeInSight(wreck, battlefield, i * 360f / WRECKS.length + random.nextFloat() * 40f,
					WRECKS_SPREAD * (0.5f + random.nextFloat() / 2f));
		}

		DebrisFieldParams params = new DebrisFieldParams(DEBRIS_RADIUS, 1f, FOREVER, FOREVER);
		params.source = DebrisFieldSource.BATTLE;
		SectorEntityToken debris = Misc.addDebrisField(system, params, random);
		placeInSight(debris, battlefield, random.nextFloat() * 360f, WRECKS_SPREAD);
	}

	/** The player was there when it happened, so there is nothing to discover. */
	private static void placeInSight(SectorEntityToken entity, SectorEntityToken around, float angle, float distance) {
		entity.setCircularOrbit(around, angle, distance, ORBIT_DAYS);
		entity.setDiscoverable(null);
		entity.setSensorProfile(null);
	}

	/** The base game's hidden systems have no way out for a fleet that can't do a transverse jump. */
	private static void addExit(StarSystemAPI system, SectorEntityToken center, float angle) {
		JumpPointAPI exit = Global.getFactory().createJumpPoint("cacs_neuko_grave_exit", "Fringe Jump-point");
		exit.setCircularOrbit(center, angle, EXIT_DISTANCE, ORBIT_DAYS);
		exit.setStandardWormholeToHyperspaceVisual();
		system.addEntity(exit);

		system.autogenerateHyperspaceJumpPoints(false, false);
		AbyssalRogueStellarObjectEPEC.setAbyssalDetectedRanges(system);
	}
}
