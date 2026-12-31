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

import java.util.OptionalInt;

import megamek.common.Hex;
import megamek.common.units.Mek;

/** Rules that differ between Core and Total Warfare urban combat. */
public abstract class RulesUrbanCombat {
    /**
     * Whether Mek movement uses the Core restrictions on reaching and leaving building roofs.
     *
     * @return true for Core roof movement
     */
    public abstract boolean usesCoreBuildingMovement();

    /**
     * Whether a Mek may use ordinary ground movement to enter this building at ground level.
     * This does not cover careful or involuntary entry.
     *
     * @param mek the entering Mek
     * @param buildingHex the destination building hex
     * @return whether ordinary entry is permitted
     */
    public abstract boolean canEnterBuildingNormally(Mek mek, Hex buildingHex);

    /**
     * Returns the modifier to a Core roof-support destroy check when one is required. Civilian structures are handled
     * separately, and Total Warfare continues to use its existing load-based collapse rules.
     *
     * @param mek the Mek moving onto a roof or bridge
     * @param structureHex the roof or bridge hex
     * @return the roll modifier, or empty when no Core support check is required
     */
    public abstract OptionalInt roofSupportCheckModifier(Mek mek, Hex structureHex);

    /**
     * Whether a Mek entering this structure's hex destroys it without a destroy check.
     *
     * @param structureHex the building or bridge hex
     * @return whether the structure is automatically destroyed
     */
    public abstract boolean mekEntryDestroysStructure(Hex structureHex);
}
