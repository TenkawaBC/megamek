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
package megamek.common.moves;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import megamek.common.GameBoardTestCase;
import megamek.common.equipment.EquipmentType;
import megamek.common.equipment.EquipmentTypeLookup;
import megamek.common.enums.MoveStepType;
import megamek.common.game.Game;
import megamek.common.options.OptionsConstants;
import megamek.common.rules.RulesManager;
import megamek.common.rules.core.CoreRulesManager;
import megamek.common.rules.totalwarfare.TWRulesManager;
import megamek.common.units.BipedMek;
import megamek.common.units.EntityMovementMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoreBuildingMovementTest extends GameBoardTestCase {
    static {
        initializeBoard("GROUND_TO_ROOF", """
              size 1 2
              hex 0101 2 "" ""
              hex 0102 0 "building:2;bldg_elev:2;bldg_cf:40" ""
              end""");
        initializeBoard("ROOF_DOWN", """
              size 1 2
              hex 0101 0 "building:2;bldg_elev:2;bldg_cf:40;road:1" ""
              hex 0102 0 "building:2;bldg_elev:1;bldg_cf:40;road:1" ""
              end""");
        initializeBoard("ROOF_UP", """
              size 1 2
              hex 0101 0 "building:2;bldg_elev:1;bldg_cf:40" ""
              hex 0102 0 "building:2;bldg_elev:2;bldg_cf:40" ""
              end""");
        initializeBoard("ROOF_TO_GROUND", """
              size 1 2
              hex 0101 0 "building:2;bldg_elev:2;bldg_cf:40" ""
              hex 0102 2 "" ""
              end""");
        initializeBoard("BUILDING_ENTRY", """
              size 1 2
              hex 0101 0 "" ""
              hex 0102 0 "building:2;bldg_elev:4;bldg_cf:40" ""
              end""");
        initializeBoard("JUMP_BETWEEN_BUILDINGS", """
              size 1 2
              hex 0101 0 "building:1;bldg_elev:2;bldg_cf:15" ""
              hex 0102 0 "building:2;bldg_elev:2;bldg_cf:40" ""
              end""");
        initializeBoard("ROAD_TO_BUILDING", """
              size 1 2
              hex 0101 1 "road:1" ""
              hex 0102 0 "building:2;bldg_elev:2;bldg_cf:40;road:1" ""
              end""");
        initializeBoard("HEAVY_ENTRY", """
              size 1 2
              hex 0101 0 "" ""
              hex 0102 0 "building:3;bldg_elev:2;bldg_cf:90" ""
              end""");
        initializeBoard("CASTLE_ENTRY", """
              size 1 2
              hex 0101 0 "" ""
              hex 0102 0 "building:2;bldg_elev:2;bldg_cf:40;core_building_class:6" ""
              end""");
    }

    private RulesManager previousRules;

    @BeforeEach
    void useCoreRules() {
        previousRules = Game.rulesManager;
        Game.rulesManager = new CoreRulesManager();
    }

    @AfterEach
    void restoreRules() {
        Game.rulesManager = previousRules;
    }

    @Test
    void groundMovementEntersBuildingRatherThanSteppingOntoRoof() {
        setBoard("GROUND_TO_ROOF");
        MovePath path = getMovePathFor(new BipedMek(), 0, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_ON, MoveStepType.FORWARDS);
        assertTrue(path.isMoveLegal());
        assertEquals(0, path.getFinalElevation());
    }

    @Test
    void roofMovementCanDescendOneLevelWithoutRoadDiscount() {
        setBoard("ROOF_DOWN");
        MovePath path = getMovePathFor(new BipedMek(), 2, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_ON, MoveStepType.FORWARDS);
        assertTrue(path.isMoveLegal());
        assertEquals(1, path.getFinalElevation());
        assertEquals(2, path.getMpUsed());
    }

    @Test
    void coreBuildingEntryCostsOneExtraMp() {
        setBoard("BUILDING_ENTRY");
        getGame().getOptions().getOption(OptionsConstants.ADVANCED_GROUND_MOVEMENT_TAC_OPS_CLIMBING).setValue(true);
        MovePath path = getMovePathFor(new BipedMek(), 0, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_ON, MoveStepType.FORWARDS);
        assertTrue(path.isMoveLegal());
        assertEquals(0, path.getFinalElevation());
        assertEquals(2, path.getMpUsed());
    }

    @Test
    void buildingEntryDoesNotReceiveRoadElevationDiscount() {
        setBoard("ROAD_TO_BUILDING");
        MovePath path = getMovePathFor(new BipedMek(), 0, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_OFF, MoveStepType.FORWARDS);
        assertTrue(path.isMoveLegal());
        assertEquals(3, path.getMpUsed());
    }

    @Test
    void normalEntryRejectsBuildingsAboveTheMekWeightClassAndCastlesBrian() {
        setBoard("HEAVY_ENTRY");
        MovePath heavy = getMovePathFor(new BipedMek(), 0, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_OFF, MoveStepType.FORWARDS);
        assertFalse(heavy.isMoveLegal());

        setBoard("CASTLE_ENTRY");
        MovePath castle = getMovePathFor(new BipedMek(), 0, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_OFF, MoveStepType.FORWARDS);
        assertFalse(castle.isMoveLegal());
    }

    @Test
    void coreJumpFromInsideCannotBeginWithAnotherBuilding() throws Exception {
        setBoard("JUMP_BETWEEN_BUILDINGS");
        BipedMek mek = new BipedMek();
        for (int i = 0; i < 3; i++) {
            mek.addEquipment(EquipmentType.get(EquipmentTypeLookup.JUMP_JET), BipedMek.LOC_CENTER_TORSO);
        }
        MovePath path = getMovePathFor(mek, 0, EntityMovementMode.BIPED,
              MoveStepType.START_JUMP, MoveStepType.FORWARDS);
        assertTrue(mek.getJumpMP() >= 2);
        assertFalse(path.isMoveLegal());
    }

    @Test
    void roofMovementCannotAscendOrReachGround() {
        setBoard("ROOF_UP");
        MovePath upward = getMovePathFor(new BipedMek(), 1, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_ON, MoveStepType.FORWARDS);
        assertFalse(upward.isMoveLegal());

        setBoard("ROOF_TO_GROUND");
        MovePath offRoof = getMovePathFor(new BipedMek(), 2, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_ON, MoveStepType.FORWARDS);
        assertFalse(offRoof.isMoveLegal());
    }

    @Test
    void totalWarfareRetainsExistingRoofMovement() {
        Game.rulesManager = new TWRulesManager();
        setBoard("GROUND_TO_ROOF");
        MovePath path = getMovePathFor(new BipedMek(), 0, EntityMovementMode.BIPED,
              MoveStepType.CLIMB_MODE_ON, MoveStepType.FORWARDS);
        assertTrue(path.isMoveLegal());
        assertEquals(2, path.getFinalElevation());
    }
}
