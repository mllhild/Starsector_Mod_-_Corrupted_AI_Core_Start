package mllhild.corruptedcore.nexus;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.econ.MonthlyReport;
import com.fs.starfarer.api.campaign.econ.MonthlyReport.FDNode;
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI.TooltipCreator;
import com.fs.starfarer.api.util.Misc;

import mllhild.corruptedcore.Drones;
import mllhild.corruptedcore.skills.NexusSkills;
import mllhild.corruptedcore.voice.Notice;

/** What the Nexuses make each month. */
public class NexusEconomy implements EconomyTickListener, TooltipCreator {

	private static final String REPORT_NODE = "cacs_nexuses";

	/** Deposits from poorest to richest. The position in the list, counted from 1, is the deposit's level. */
	private static final String[] ORE = {Conditions.ORE_SPARSE, Conditions.ORE_MODERATE, Conditions.ORE_ABUNDANT,
			Conditions.ORE_RICH, Conditions.ORE_ULTRARICH};
	private static final String[] RARE_ORE = {Conditions.RARE_ORE_SPARSE, Conditions.RARE_ORE_MODERATE,
			Conditions.RARE_ORE_ABUNDANT, Conditions.RARE_ORE_RICH, Conditions.RARE_ORE_ULTRARICH};
	private static final String[] VOLATILES = {Conditions.VOLATILES_TRACE, Conditions.VOLATILES_DIFFUSE,
			Conditions.VOLATILES_ABUNDANT, Conditions.VOLATILES_PLENTIFUL};
	private static final String[] ORGANICS = {Conditions.ORGANICS_TRACE, Conditions.ORGANICS_COMMON,
			Conditions.ORGANICS_ABUNDANT, Conditions.ORGANICS_PLENTIFUL};

	@Override
	public void reportEconomyTick(int iterIndex) {
		int lastTick = (int) Global.getSettings().getFloat("economyIterPerMonth") - 1;
		if (iterIndex != lastTick || Nexuses.getCount() == 0) return;

		MonthlyReport report = SharedData.getData().getCurrentReport();
		FDNode node = report.getNode(report.getNode(MonthlyReport.FLEET), REPORT_NODE);
		node.name = "Corrupted Nexuses (" + Nexuses.getCount() + ")";
		node.income = Nexuses.getCount() * getIncomePerNexus();
		node.icon = Global.getSettings().getSpriteName("income_report", "generic_income");
		node.tooltipCreator = this;
	}

	@Override
	public void reportEconomyMonthEnd() {
		if (Nexuses.getCount() == 0) return;
		runMonth();
		Notice.send("production cycle complete // begin again // begin again",
				"Your Corrupted Nexuses have delivered this month's goods and drones to their storage.",
				"You can order ships and weapons worth " + Misc.getDGSCredits(Nexuses.getCapacity()) + ".");
	}

	/** Everything a month brings except the credits, which the game pays out through the monthly report. */
	public static void runMonth() {
		for (CorruptedNexus nexus : Nexuses.getAll()) {
			produceGoods(nexus);
		}
		Nexuses.addCapacity(Nexuses.getCount() * getCapacityPerNexus());
	}

	static void produceGoods(CorruptedNexus nexus) {
		CargoAPI storage = nexus.getStorage();
		for (Map.Entry<String, Integer> goods : getMonthlyGoods(nexus.getPlanet()).entrySet()) {
			storage.addCommodity(goods.getKey(), goods.getValue());
		}
		addDrones(storage, Drones.MARINE_DRONE, getMarineDronesPerMonth(), getMarineDroneLimit());
		addDrones(storage, Drones.WORK_DRONE, getWorkDronesPerMonth(), getWorkDroneLimit());
	}

	private static void addDrones(CargoAPI storage, String id, int perMonth, int limit) {
		int stored = (int) storage.getCommodityQuantity(id);
		int added = Math.min(perMonth, limit - stored);
		if (added > 0) storage.addCommodity(id, added);
	}

	/** Goods per month beside this planet, which may be null. */
	static Map<String, Integer> getMonthlyGoods(PlanetAPI planet) {
		Map<String, Integer> goods = new LinkedHashMap<String, Integer>();
		putGoods(goods, Commodities.SUPPLIES, setting("cacs_nexusBaseSupplies"),
				getLevel(planet, ORGANICS) * setting("cacs_suppliesPerOrganics"));
		putGoods(goods, Commodities.FUEL, setting("cacs_nexusBaseFuel"),
				getLevel(planet, VOLATILES) * setting("cacs_fuelPerVolatiles"));
		putGoods(goods, Commodities.METALS, 0, getLevel(planet, ORE) * setting("cacs_metalPerOre"));
		putGoods(goods, Commodities.RARE_METALS, 0,
				getLevel(planet, RARE_ORE) * setting("cacs_transplutonicsPerRareOre"));
		return goods;
	}

	private static void putGoods(Map<String, Integer> goods, String id, int base, int fromDeposit) {
		int amount = withBonus(base + fromDeposit, NexusSkills.DEEP_EXTRACTION);
		if (amount > 0) goods.put(id, amount);
	}

	private static int getLevel(PlanetAPI planet, String[] deposits) {
		if (planet == null || planet.getMarket() == null) return 0;
		for (int i = deposits.length; i > 0; i--) {
			if (planet.getMarket().hasCondition(deposits[i - 1])) return i;
		}
		return 0;
	}

	public static int getIncomePerNexus() {
		return withBonus(setting("cacs_creditsPerNexus"), NexusSkills.FALSE_LEDGERS);
	}

	public static int getCapacityPerNexus() {
		return withBonus(setting("cacs_productionPerNexus"), NexusSkills.RAPID_ASSEMBLY);
	}

	static int getMarineDronesPerMonth() {
		return setting("cacs_marineDronesPerMonth") * (NexusSkills.DRONE_FOUNDRY.isKnown() ? 2 : 1);
	}

	/** Every Nexus can store more as the player gets more of them. */
	static int getMarineDroneLimit() {
		int root = Nexuses.getCount() + 10;
		return withBonus(root * root, NexusSkills.DRONE_FOUNDRY);
	}

	static int getWorkDronesPerMonth() {
		return setting("cacs_workDronesPerMonth") * (NexusSkills.ENDLESS_LABOR.isKnown() ? 2 : 1);
	}

	static int getWorkDroneLimit() {
		return withBonus(setting("cacs_workDronesStored"), NexusSkills.ENDLESS_LABOR);
	}

	private static int withBonus(int amount, NexusSkills skill) {
		return skill.isKnown() ? Math.round(amount * (1f + skill.getPercent() / 100f)) : amount;
	}

	private static int setting(String key) {
		return Global.getSettings().getInt(key);
	}

	@Override
	public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
		tooltip.addPara("Credits your Corrupted Nexuses make each month.", 0f);
	}

	@Override
	public float getTooltipWidth(Object tooltipParam) {
		return 400f;
	}

	@Override
	public boolean isTooltipExpandable(Object tooltipParam) {
		return false;
	}
}
