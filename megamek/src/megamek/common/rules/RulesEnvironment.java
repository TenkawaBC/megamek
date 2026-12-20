package megamek.common.rules;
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
import megamek.common.units.Entity;

public abstract class RulesEnvironment {

    /**
     * Gets the piloting skill roll penalty for the current gravity.
     * PlanetaryConditions remains the data holder; the rules implementation determines
     * which edition's gravity calculations apply.
     */
    public abstract int getGravityPilotPenalty(PlanetaryConditions conditions, boolean isJumping);

    /**
     * Gets the piloting skill roll penalty imposed by wind.
     */
    public abstract int getWindPilotPenalty(Wind wind, Entity entity);

    /**
     * Gets the movement modifier imposed by planetary and weather conditions.
     */
    public abstract int getMovementMods(PlanetaryConditions conditions, Entity entity);

    /**
     * Heat applied by extreme heat during the Heat Phase.
     */
    public abstract int getExtremeHeatBuildup(PlanetaryConditions conditions);

    /**
     * Heat dissipated by extreme cold during the Heat Phase.
     */
    public abstract int getExtremeColdDissipation(PlanetaryConditions conditions);

    /**
     * Modifier to shutdown and ammunition-explosion avoid numbers.
     * Positive values apply to extreme heat; negative values apply to extreme cold.
     */
    public abstract int getExtremeTemperatureAvoidModifier(PlanetaryConditions conditions);

    /**
     * Additional life-support damage from extreme cold.
     */
    public abstract int getExtremeColdLifeSupportDamage(PlanetaryConditions conditions, int heat);

    /**
     * Additional life-support damage from extreme heat.
     */
    public abstract int getExtremeHeatLifeSupportExtraDamage(PlanetaryConditions conditions, int heat,
          int normalLifeSupportDamage);

    /**
     * Gets the to-hit penalty for light conditions.
     *
     * @param light
     * @param isWeapon
     *
     * @return
     */
    public abstract int getLightHitPenalty(Light light, boolean isWeapon);
}
