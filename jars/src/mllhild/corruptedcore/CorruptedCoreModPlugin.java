package mllhild.corruptedcore;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;

import mllhild.corruptedcore.start.Blueprints;
import mllhild.corruptedcore.start.CorruptedStart;
import mllhild.corruptedcore.uaf.Aer1a;
import mllhild.corruptedcore.voice.Texts;

public class CorruptedCoreModPlugin extends BaseModPlugin {

	@Override
	public void onApplicationLoad() {
		// The codex shows some of them before a game is loaded.
		Texts.load();
		// Crew Replacer sorts its jobs when a game loads, so drones only have to be registered before that.
		Drones.register();
	}

	@Override
	public void onGameLoad(boolean newGame) {
		Texts.load();
		// Settings and skill tags outlive a save, so always undo the previous save's changes first.
		CorruptedRules.restoreGlobals();
		if (newGame && CorruptedStart.isActive()) {
			CorruptedStart.begin();
		} else if (CorruptedRules.isActive()) {
			CorruptedRules.apply();
			Blueprints.removeForgottenShips();
			Aer1a.register();
		}
		Global.getSector().addTransientScript(new CorruptedFleetScript());
	}

	@Override
	public void beforeGameSave() {
		Blueprints.keepLearnedShips();
	}
}
