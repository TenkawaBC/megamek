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
package megamek.common.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import megamek.common.Hex;
import megamek.common.enums.CoreBuildingClass;
import megamek.common.enums.UrbanStructureType;
import megamek.common.rules.core.CoreRulesTerrain;
import megamek.common.rules.core.CoreRulesUrbanCombat;
import megamek.common.rules.totalwarfare.TWRulesUrbanCombat;
import megamek.common.units.EntityWeightClass;
import megamek.common.units.Mek;
import megamek.common.units.Terrain;
import megamek.common.units.Terrains;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoreBuildingClassTest {
    @ParameterizedTest
    @CsvSource({"LIGHT, 8, 7, 1, 1", "MEDIUM, 10, 9, 2, 2", "HEAVY, 14, 10, 3, 3",
          "HARDENED, 16, 11, 4, 4", "CASTLE_BRIAN, 20, 13, 5, 5"})
    void tableValues(CoreBuildingClass building, int threshold, int target, int support, int heat) {
        assertEquals(threshold, building.threshold().orElseThrow());
        assertEquals(target, building.destroyTarget().orElseThrow());
        assertEquals(support, building.roofSupportWeightClass().orElseThrow());
        assertEquals(heat, building.fireHeatPerLevel().orElseThrow());
    }

    @Test
    void civilianHasNoMekScaleValues() {
        assertTrue(CoreBuildingClass.CIVILIAN.threshold().isEmpty());
        assertTrue(CoreBuildingClass.CIVILIAN.destroyTarget().isEmpty());
        assertTrue(CoreBuildingClass.CIVILIAN.roofSupportWeightClass().isEmpty());
        assertTrue(CoreBuildingClass.CIVILIAN.fireHeatPerLevel().isEmpty());
    }

    @Test
    void forcedEntryUsesWeightAndActiveTsmButNeverAllowsCastleBrian() {
        assertFalse(CoreBuildingClass.HEAVY.permitsForcedEntry(EntityWeightClass.WEIGHT_MEDIUM, false));
        assertTrue(CoreBuildingClass.HEAVY.permitsForcedEntry(EntityWeightClass.WEIGHT_MEDIUM, true));
        assertTrue(CoreBuildingClass.LIGHT.permitsForcedEntry(EntityWeightClass.WEIGHT_LIGHT, false));
        assertFalse(CoreBuildingClass.CASTLE_BRIAN.permitsForcedEntry(EntityWeightClass.WEIGHT_SUPER_HEAVY, true));
    }

    @Test
    void normalEntryUsesCoreWeightClassAndKeepsTotalWarfareUnrestricted() {
        Mek mek = mock(Mek.class);
        when(mek.getWeightClass()).thenReturn(EntityWeightClass.WEIGHT_MEDIUM);
        Hex heavy = new Hex(0, "building:3;bldg_elev:2;bldg_cf:90", null);
        Hex civilian = new Hex(0, "building:3;bldg_elev:2;bldg_cf:90;core_building_class:1", null);
        Hex castle = new Hex(0, "building:3;bldg_elev:2;bldg_cf:90;core_building_class:6", null);
        CoreRulesUrbanCombat core = new CoreRulesUrbanCombat();
        TWRulesUrbanCombat tw = new TWRulesUrbanCombat();
        assertFalse(core.canEnterBuildingNormally(mek, heavy));
        assertTrue(core.canEnterBuildingNormally(mek, civilian));
        assertFalse(core.canEnterBuildingNormally(mek, castle));
        assertTrue(tw.canEnterBuildingNormally(mek, heavy));
        assertTrue(core.mekEntryDestroysStructure(civilian));
        assertFalse(core.mekEntryDestroysStructure(heavy));
        assertFalse(tw.mekEntryDestroysStructure(civilian));
        Hex light = new Hex(0, "building:1;bldg_elev:2;bldg_cf:15", null);
        assertEquals(2, core.roofSupportCheckModifier(mek, light).orElseThrow());
        assertTrue(tw.roofSupportCheckModifier(mek, light).isEmpty());
        when(mek.hasActiveTSM()).thenReturn(true);
        assertTrue(core.canEnterBuildingNormally(mek, heavy));
        assertFalse(core.canEnterBuildingNormally(mek, castle));
    }

    @ParameterizedTest
    @CsvSource({"LIGHT, 1, -1", "LIGHT, 2, 2", "LIGHT, 3, 4", "MEDIUM, 4, 4",
          "HARDENED, 5, 2", "CASTLE_BRIAN, 5, -1", "CIVILIAN, 5, -1"})
    void roofSupportModifiers(CoreBuildingClass building, int weightClass, int expected) {
        assertEquals(expected, building.roofSupportCheckModifier(weightClass).orElse(-1));
    }

    @ParameterizedTest
    @CsvSource({"1, LIGHT", "2, MEDIUM", "3, HEAVY", "4, HARDENED", "5, HARDENED"})
    void existingBuildingTypeMapsWithoutChangingMapData(int type, CoreBuildingClass expected) {
        Hex hex = new Hex(0, new Terrain[] {new Terrain(Terrains.BUILDING, type)}, null);
        assertEquals(expected, CoreBuildingClass.fromHex(hex));
    }

    @Test
    void explicitClassOverridesUnderlyingConstruction() {
        Hex hex = new Hex(0, new Terrain[] {new Terrain(Terrains.BUILDING, 2),
              new Terrain(Terrains.CORE_BUILDING_CLASS, 1)}, null);
        assertEquals(CoreBuildingClass.CIVILIAN, CoreBuildingClass.fromHex(hex));
        hex.addTerrain(new Terrain(Terrains.CORE_BUILDING_CLASS, 6));
        assertEquals(CoreBuildingClass.CASTLE_BRIAN, CoreBuildingClass.fromHex(hex));
    }

    @Test
    void buildingIgnitionUsesCoreClassAndHeightEvenWithMixedTerrain() {
        CoreRulesTerrain terrain = new CoreRulesTerrain();
        Hex hex = new Hex(0, new Terrain[] {new Terrain(Terrains.BUILDING, 2),
              new Terrain(Terrains.BLDG_ELEV, 3), new Terrain(Terrains.WOODS, 1),
              new Terrain(Terrains.CORE_BUILDING_CLASS, 6)}, null);
        assertEquals(15, terrain.fireIgnitionHeatThreshold(hex));
        assertFalse(terrain.fireIgnitionThresholdMet(hex, 14, 0));
        assertTrue(terrain.fireIgnitionThresholdMet(hex, 15, 0));
        hex.addTerrain(new Terrain(Terrains.CORE_BUILDING_CLASS, 1));
        assertFalse(terrain.isFireIgnitable(hex));
        assertEquals(0, terrain.fireIgnitionHeatThreshold(hex));
    }

    @ParameterizedTest
    @CsvSource({"building:1, BUILDING", "building:2;bldg_class:1, HANGAR",
          "building:2;bldg_class:2, FORTRESS", "building:2;bldg_class:3, GUN_EMPLACEMENT",
          "building:5, WALL", "bridge:1, BRIDGE", "fuel_tank:1, FUEL_TANK"})
    void structureSubtypeIsIndependentOfStrength(String terrain, UrbanStructureType expected) {
        assertEquals(expected, UrbanStructureType.fromHex(new Hex(0, terrain, null)));
    }
}
