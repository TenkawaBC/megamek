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
package megamek.common.enums;

import megamek.common.Hex;
import megamek.common.units.IBuilding;
import megamek.common.units.Terrains;

/** Structural uses represented by MegaMek terrain, independent of construction strength. */
public enum UrbanStructureType {
    BUILDING, HANGAR, FORTRESS, GUN_EMPLACEMENT, WALL, BRIDGE, FUEL_TANK;

    /**
     * Classifies the structure in a hex without changing its existing map representation.
     *
     * @throws IllegalArgumentException if the hex has no supported structure or has an unknown building class
     */
    public static UrbanStructureType fromHex(Hex hex) {
        if (hex.containsTerrain(Terrains.BUILDING)) {
            if (BuildingType.getType(hex.terrainLevel(Terrains.BUILDING)) == BuildingType.WALL) {
                return WALL;
            }
            if (!hex.containsTerrain(Terrains.BLDG_CLASS)) {
                return BUILDING;
            }
            return switch (hex.terrainLevel(Terrains.BLDG_CLASS)) {
                case IBuilding.STANDARD -> BUILDING;
                case IBuilding.HANGAR -> HANGAR;
                case IBuilding.FORTRESS -> FORTRESS;
                case IBuilding.GUN_EMPLACEMENT -> GUN_EMPLACEMENT;
                default -> throw new IllegalArgumentException("Unknown building class");
            };
        }
        if (hex.containsTerrain(Terrains.BRIDGE)) {
            return BRIDGE;
        }
        if (hex.containsTerrain(Terrains.FUEL_TANK)) {
            return FUEL_TANK;
        }
        throw new IllegalArgumentException("Hex has no supported structure");
    }
}
