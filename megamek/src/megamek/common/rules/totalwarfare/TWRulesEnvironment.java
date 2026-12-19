package megamek.common.rules.totalwarfare;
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
 *
 * NOTICE: The MegaMek organization is a non-profit group of volunteers
 * creating free software for the BattleTech community.
 *
 * MechWarrior, BattleMech, `Mech and AeroTech are registered trademarks
 * of The Topps Company, Inc. All Rights Reserved.
 *
 * Catalyst Game Labs and the Catalyst Game Labs logo are trademarks of
 * InMediaRes Productions, LLC.
 *
 * MechWarrior Copyright Microsoft Corporation. MegaMek was created under
 * Microsoft's "Game Content Usage Rules"
 * <https://www.xbox.com/en-US/developers/rules> and it is not endorsed by or
 * affiliated with Microsoft.
 */


import megamek.common.rules.RulesEnvironment;
import megamek.common.planetaryConditions.PlanetaryConditions;
import megamek.common.units.Entity;

public class TWRulesEnvironment extends RulesEnvironment {

    @Override
    public int getGravityPilotPenalty(PlanetaryConditions conditions) {
        return (int) Math.floor(Math.abs(conditions.getGravity() - 1.0f) / 0.5f);
    }

    @Override
    public int getWindPilotPenalty(PlanetaryConditions conditions, Entity entity) {
        return conditions.getLegacyWindPilotPenalty(entity);
    }

    @Override
    public int getMovementMods(PlanetaryConditions conditions, Entity entity) {
        return conditions.getLegacyMovementMods(entity);
    }

    @Override
    public int getExtremeHeatBuildup(PlanetaryConditions conditions) {
        if (conditions.getTemperature() <= 50) {
            return 0;
        }
        return conditions.getTemperatureDifference(50, -30);
    }

    @Override
    public int getExtremeColdDissipation(PlanetaryConditions conditions) {
        if (conditions.getTemperature() >= -30) {
            return 0;
        }
        return conditions.getTemperatureDifference(50, -30);
    }

    @Override
    public int getExtremeTemperatureAvoidModifier(PlanetaryConditions conditions) {
        return 0;
    }

    @Override
    public int getExtremeColdLifeSupportDamage(PlanetaryConditions conditions, int heat) {
        return 0;
    }

    @Override
    public int getExtremeHeatLifeSupportExtraDamage(PlanetaryConditions conditions, int heat,
          int normalLifeSupportDamage) {
        return 0;
    }
}
