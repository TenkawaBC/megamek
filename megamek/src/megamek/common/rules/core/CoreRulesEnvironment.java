package megamek.common.rules.core;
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


import megamek.common.planetaryConditions.Light;
import megamek.common.planetaryConditions.PlanetaryConditions;
import megamek.common.planetaryConditions.Wind;
import megamek.common.rules.RulesEnvironment;
import megamek.common.units.Entity;
import megamek.common.units.Mek;

public class CoreRulesEnvironment extends RulesEnvironment {

    /**
     * Core Rulebook p. 121: if gravity is outside Terran standard, a jumping
     * A unit requires a PSR with a -1 modifier.
     */
    @Override
    public int getGravityPilotPenalty(PlanetaryConditions conditions, boolean isJumping) {
        float gravity = conditions.getGravity();
        if (gravity >= 0.95f && gravity <= 1.04f) {
            return 0;
        }
        return isJumping ? 1 : 0;
    }

    /**
     * Core Rulebook p. 121: gale-force wind gives a unit not inside a building
     * a +1 PSR modifier.
     */
    @Override
    public int getWindPilotPenalty(Wind wind, Entity entity) {
        if (wind != Wind.CALM && entity instanceof Mek) {
            return 1;
        }
        return 0;
    }

    /**
     * Core Rulebook battlefield conditions replace the Total Warfare weather
     * tables. The remaining PlanetaryConditions data is kept in the shared data
     * object for save compatibility.
     */
    @Override
    public int getMovementMods(PlanetaryConditions conditions, Entity entity) {
        return 0;
    }

    @Override
    public int getExtremeHeatBuildup(PlanetaryConditions conditions) {
        return conditions.getExtremeHeatLevel() * 2;
    }

    @Override
    public int getExtremeColdDissipation(PlanetaryConditions conditions) {
        return conditions.getExtremeColdLevel() * 2;
    }

    @Override
    public int getExtremeTemperatureAvoidModifier(PlanetaryConditions conditions) {
        if (conditions.getExtremeHeatLevel() > 0) {
            return conditions.getExtremeHeatLevel();
        }
        return -conditions.getExtremeColdLevel();
    }

    @Override
    public int getExtremeColdLifeSupportDamage(PlanetaryConditions conditions, int heat) {
        int hits = conditions.getExtremeColdLevel();
        int negated = (heat >= 21) ? 3 : (heat >= 11) ? 2 : (heat >= 5) ? 1 : 0;
        return Math.max(0, hits - negated);
    }

    @Override
    public int getExtremeHeatLifeSupportExtraDamage(PlanetaryConditions conditions, int heat,
          int normalLifeSupportDamage) {
        return (normalLifeSupportDamage > 0) ? conditions.getExtremeHeatLevel() : 0;
    }

    /**
     * Core Rulebook p.121: No night penalties
     */
    @Override
    public int getLightHitPenalty(Light light, boolean isWeapon) {
        return 0;
    }
}
