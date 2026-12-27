package mllhild.corruptedcore;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;

public class CorruptedCoreModPlugin extends BaseModPlugin {

	@Override
	public void onApplicationLoad() {
		// Crew Replacer sorts its jobs when a game loads, so drones only have to be registered before that.
		Drones.register();
	}

	@Override
	public void onGameLoad(boolean newGame) {
		// Settings and skill tags outlive a save, so always undo the previous save's changes first.
		CorruptedRules.restoreGlobals();
		if (CorruptedRules.isActive()) {
			CorruptedRules.apply();
		}
		Global.getSector().addTransientScript(new CorruptedFleetScript());
	}
}
