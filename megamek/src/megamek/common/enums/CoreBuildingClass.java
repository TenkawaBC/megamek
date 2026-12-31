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

import java.util.OptionalInt;

import megamek.common.Hex;
import megamek.common.units.EntityWeightClass;
import megamek.common.units.Terrains;

/** Building classes and fixed values from the Core Rulebook Buildings Table, p. 131. */
public enum CoreBuildingClass {
    CIVILIAN(0, 0, 0, 0),
    LIGHT(8, 7, EntityWeightClass.WEIGHT_LIGHT, 1),
    MEDIUM(10, 9, EntityWeightClass.WEIGHT_MEDIUM, 2),
    HEAVY(14, 10, EntityWeightClass.WEIGHT_HEAVY, 3),
    HARDENED(16, 11, EntityWeightClass.WEIGHT_ASSAULT, 4),
    CASTLE_BRIAN(20, 13, EntityWeightClass.WEIGHT_SUPER_HEAVY, 5);

    private final int threshold;
    private final int destroyTarget;
    private final int roofSupportWeightClass;
    private final int heatPerLevel;

    CoreBuildingClass(int threshold, int destroyTarget, int roofSupportWeightClass, int heatPerLevel) {
        this.threshold = threshold;
        this.destroyTarget = destroyTarget;
        this.roofSupportWeightClass = roofSupportWeightClass;
        this.heatPerLevel = heatPerLevel;
    }

    /** A civilian building has no threshold or destroy check. */
    public OptionalInt threshold() {
        return this == CIVILIAN ? OptionalInt.empty() : OptionalInt.of(threshold);
    }

    /** A civilian building has no threshold or destroy check. */
    public OptionalInt destroyTarget() {
        return this == CIVILIAN ? OptionalInt.empty() : OptionalInt.of(destroyTarget);
    }

    /** A civilian roof supports no Mek weight class. */
    public OptionalInt roofSupportWeightClass() {
        return this == CIVILIAN ? OptionalInt.empty() : OptionalInt.of(roofSupportWeightClass);
    }

    /**
     * Returns the modifier for a roof-support destroy check, or empty when no check is required. Civilian structures
     * are destroyed rather than checked when a Mek enters.
     *
     * @param weightClass the Mek's weight class
     * @return the destroy-check roll modifier, if a check is required
     */
    public OptionalInt roofSupportCheckModifier(int weightClass) {
        if ((this == CIVILIAN) || (weightClass <= roofSupportWeightClass)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(2 * (weightClass - roofSupportWeightClass));
    }

    /** Collapse damage from the given number of levels above a Mek (p. 137). Civilian buildings deal none. */
    public int collapseDamage(int levels) {
        return threshold * levels / 2;
    }

    /** A civilian building is destroyed by heat rather than ignited. */
    public OptionalInt fireHeatPerLevel() {
        return this == CIVILIAN ? OptionalInt.empty() : OptionalInt.of(heatPerLevel);
    }

    /**
     * Whether a Mek's weight permits forced entry. Active TSM permits one stronger class, but never a Castle Brian.
     */
    public boolean permitsForcedEntry(int weightClass, boolean activeTsm) {
        if (this == CIVILIAN || this == CASTLE_BRIAN) {
            return false;
        }
        return Math.max(EntityWeightClass.WEIGHT_LIGHT, weightClass) + (activeTsm ? 1 : 0)
              >= roofSupportWeightClass;
    }

    /** Converts existing TW map construction types without changing their serialized values. */
    public static CoreBuildingClass fromHex(Hex hex) {
        if (hex.containsTerrain(Terrains.CORE_BUILDING_CLASS)) {
            return switch (hex.terrainLevel(Terrains.CORE_BUILDING_CLASS)) {
                case 1 -> CIVILIAN;
                case 2 -> LIGHT;
                case 3 -> MEDIUM;
                case 4 -> HEAVY;
                case 5 -> HARDENED;
                case 6 -> CASTLE_BRIAN;
                default -> throw new IllegalArgumentException("Invalid Core building class marker");
            };
        }
        int terrainType = hex.containsTerrain(Terrains.BUILDING) ? Terrains.BUILDING : Terrains.BRIDGE;
        if (!hex.containsTerrain(terrainType)) {
            throw new IllegalArgumentException("Hex has no building or bridge");
        }
        return switch (BuildingType.getType(hex.terrainLevel(terrainType))) {
            case LIGHT -> LIGHT;
            case MEDIUM -> MEDIUM;
            case HEAVY -> HEAVY;
            case HARDENED, WALL -> HARDENED;
            default -> throw new IllegalArgumentException("Unknown building construction type");
        };
    }
}
