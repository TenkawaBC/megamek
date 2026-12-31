/*
 * Copyright (C) 2026 The MegaMek Team. All Rights Reserved.
 *
 * This file is part of MegaMek.
 *
 * MegaMek is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License (GPL),
 * version 3 or (at your option) any later version,
 * as published by the Free Software Foundation.
 *
 * MegaMek is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * A copy of the GPL should have been included with this project;
 * if not, see <https://www.gnu.org/licenses/>.
 */
package megamek.server.totalWarfare;

import java.util.OptionalInt;
import java.util.Vector;

import megamek.common.Hex;
import megamek.common.Report;
import megamek.common.board.Coords;
import megamek.common.enums.CoreBuildingClass;
import megamek.common.game.Game;
import megamek.common.rolls.PilotingRollData;
import megamek.common.rolls.Roll;
import megamek.common.units.Entity;
import megamek.common.units.EntityMovementMode;
import megamek.common.units.EntityMovementType;
import megamek.common.units.IBuilding;
import megamek.common.units.Mek;
import megamek.common.units.Terrains;

/** Resolves Core Rulebook building entry and roof support (pp. 132-135). */
class CoreUrbanCombatHandler extends AbstractTWRuleHandler {

    private static final int FORCED_ENTRY_MODIFIER = 1;

    CoreUrbanCombatHandler(TWGameManager gameManager) {
        super(gameManager);
    }

    /** Whether this unit uses the Core building rules instead of the Total Warfare ones. */
    static boolean appliesTo(Entity entity) {
        return (entity instanceof Mek)
              && (entity.getMovementMode() != EntityMovementMode.WIGE)
              && Game.rulesManager.getRulesUrbanCombat().usesCoreBuildingMovement();
    }

    /**
     * Resolves a Mek entering a building hex at ground level.
     *
     * @param involuntary whether the Mek was displaced into the hex, which succeeds but forces a Destroy Check
     */
    void enterBuilding(Mek mek, IBuilding bldg, Coords lastPos, Coords curPos, EntityMovementType moveType,
          boolean involuntary, Vector<Report> reports) {
        Hex hex = structureHex(bldg, curPos);
        if (hex == null) {
            return;
        }
        if (Game.rulesManager.getRulesUrbanCombat().mekEntryDestroysStructure(hex)) {
            destroyCivilianStructure(mek, bldg, curPos, reports);
            return;
        }
        if (!involuntary) {
            PilotingRollData psr = mek.getBasePilotingRoll(moveType);
            psr.addModifier(FORCED_ENTRY_MODIFIER, "forced entry into a building");
            // A failed entry roll does not cause a fall
            if (gameManager.doSkillCheckWhileMoving(mek, mek.getElevation(), lastPos, curPos, psr, false, reports)
                  <= 0) {
                return;
            }
        }
        destroyCheck(mek, bldg, curPos, 0, reports);
    }

    /**
     * Resolves a Mek arriving on a roof or bridge.
     *
     * @return true if the structure hex was destroyed
     */
    boolean arriveOnStructure(Mek mek, IBuilding bldg, Coords coords, Vector<Report> reports) {
        Hex hex = structureHex(bldg, coords);
        if ((hex == null) || ((mek.getElevation() != hex.terrainLevel(Terrains.BLDG_ELEV))
              && (mek.getElevation() != hex.terrainLevel(Terrains.BRIDGE_ELEV)))) {
            return false;
        }
        if (Game.rulesManager.getRulesUrbanCombat().mekEntryDestroysStructure(hex)) {
            destroyCivilianStructure(mek, bldg, coords, reports);
            return true;
        }
        OptionalInt modifier = Game.rulesManager.getRulesUrbanCombat().roofSupportCheckModifier(mek, hex);
        return modifier.isPresent() && destroyCheck(mek, bldg, coords, modifier.getAsInt(), reports);
    }

    private Hex structureHex(IBuilding bldg, Coords coords) {
        if (!bldg.isIn(coords)) {
            return null;
        }
        Hex hex = getGame().getBoard(bldg.getBoardId()).getHex(coords);
        return (hex.containsTerrain(Terrains.BUILDING) || hex.containsTerrain(Terrains.BRIDGE)) ? hex : null;
    }

    private void destroyCivilianStructure(Mek mek, IBuilding bldg, Coords coords, Vector<Report> reports) {
        Report report = new Report(6484);
        report.subject = mek.getId();
        report.add(bldg.getName());
        report.addDesc(mek);
        report.add(coords.getBoardNum());
        reports.add(report);
        // The Mek ends at ground level and takes no damage
        mek.setElevation(0);
        collapse(mek, bldg, coords, reports);
    }

    private boolean destroyCheck(Mek mek, IBuilding bldg, Coords coords, int modifier, Vector<Report> reports) {
        int target = CoreBuildingClass.fromHex(structureHex(bldg, coords)).destroyTarget().orElseThrow();
        Roll roll = gameManager.rollDestroyCheck();
        boolean destroyed = roll.getIntValue() + modifier >= target;

        Report report = new Report(6481);
        report.subject = mek.getId();
        report.addDesc(mek);
        report.add(coords.getBoardNum());
        report.add(target);
        report.add(roll);
        report.add((modifier == 0) ? "" : " +" + modifier);
        report.choose(destroyed);
        reports.add(report);

        if (destroyed) {
            collapse(mek, bldg, coords, reports);
        }
        return destroyed;
    }

    private void collapse(Mek mek, IBuilding bldg, Coords coords, Vector<Report> reports) {
        Coords oldPosition = mek.getPosition();
        // The Mek must be counted in the collapsing hex, not where its move started
        mek.setPosition(coords);
        gameManager.collapseBuilding(bldg, getGame().getPositionMapMulti(), coords, reports);
        if (coords.equals(mek.getPosition()) && !mek.isProne()) {
            mek.setPosition(oldPosition);
        }
    }
}
