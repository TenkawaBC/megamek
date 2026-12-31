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
package megamek.common.rules.totalwarfare;

import java.util.OptionalInt;

import megamek.common.Hex;
import megamek.common.rules.RulesUrbanCombat;
import megamek.common.units.Mek;

/** Urban combat rules from Total Warfare. */
public class TWRulesUrbanCombat extends RulesUrbanCombat {
    /** {@inheritDoc} */
    @Override
    public boolean usesCoreBuildingMovement() {
        return false;
    }

    /** {@inheritDoc} Total Warfare does not use Core's weight-class entry restrictions. */
    @Override
    public boolean canEnterBuildingNormally(Mek mek, Hex buildingHex) {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public OptionalInt roofSupportCheckModifier(Mek mek, Hex structureHex) {
        return OptionalInt.empty();
    }

    /** {@inheritDoc} */
    @Override
    public boolean mekEntryDestroysStructure(Hex structureHex) {
        return false;
    }
}
