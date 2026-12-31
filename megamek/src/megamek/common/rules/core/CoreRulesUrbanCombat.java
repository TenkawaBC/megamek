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
package megamek.common.rules.core;

import java.util.OptionalInt;

import megamek.common.Hex;
import megamek.common.enums.CoreBuildingClass;
import megamek.common.rules.RulesUrbanCombat;
import megamek.common.units.Mek;

/** Urban combat rules from the Core Rulebook. */
public class CoreRulesUrbanCombat extends RulesUrbanCombat {
    /** {@inheritDoc} Core pp. 132 and 134. */
    @Override
    public boolean usesCoreBuildingMovement() {
        return true;
    }

    /** {@inheritDoc} Core pp. 131-133. */
    @Override
    public boolean canEnterBuildingNormally(Mek mek, Hex buildingHex) {
        CoreBuildingClass buildingClass = CoreBuildingClass.fromHex(buildingHex);
        return (buildingClass == CoreBuildingClass.CIVILIAN)
              || buildingClass.permitsForcedEntry(mek.getWeightClass(), mek.hasActiveTSM());
    }

    /** {@inheritDoc} Core pp. 131 and 134-135. */
    @Override
    public OptionalInt roofSupportCheckModifier(Mek mek, Hex structureHex) {
        return CoreBuildingClass.fromHex(structureHex).roofSupportCheckModifier(mek.getWeightClass());
    }

    /** {@inheritDoc} Core pp. 130-132. */
    @Override
    public boolean mekEntryDestroysStructure(Hex structureHex) {
        return CoreBuildingClass.fromHex(structureHex) == CoreBuildingClass.CIVILIAN;
    }
}
