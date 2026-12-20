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


import megamek.common.battleArmor.BattleArmor;
import megamek.common.planetaryConditions.Atmosphere;
import megamek.common.planetaryConditions.Light;
import megamek.common.planetaryConditions.PlanetaryConditions;
import megamek.common.planetaryConditions.Wind;
import megamek.common.rules.RulesEnvironment;
import megamek.common.units.ConvInfantry;
import megamek.common.units.Entity;
import megamek.common.units.Infantry;
import megamek.common.units.Mek;
import megamek.common.units.ProtoMek;
import megamek.common.units.Tank;
import megamek.common.units.VTOL;

public class TWRulesEnvironment extends RulesEnvironment {

    @Override
    public int getGravityPilotPenalty(PlanetaryConditions conditions, boolean isJumping) {
        return (int) Math.floor(Math.abs(conditions.getGravity() - 1.0f) / 0.5f);
    }

    @Override
    public int getWindPilotPenalty(Wind wind, Entity entity) {
        int penalty = 0;

        switch (wind) {
            case Wind.MOD_GALE:
                if ((entity instanceof VTOL) || entity.getMovementMode().isWiGE()) {
                    penalty = 1;
                }
                break;
            case Wind.STRONG_GALE:
                if ((entity instanceof VTOL) || entity.getMovementMode().isHoverOrWiGE()) {
                    penalty = 2;
                } else if ((entity instanceof Mek) || (entity.isAirborne())) {
                    penalty = 1;
                }
                break;
            case STORM:
                if ((entity instanceof VTOL) || (entity instanceof Mek) || entity.getMovementMode().isHoverOrWiGE()) {
                    penalty = 3;
                } else if (entity.isAirborne()) {
                    penalty = 2;
                }
                break;
            case Wind.TORNADO_F1_TO_F3:
                penalty = 3;
                break;
            case TORNADO_F4:
                penalty = 5;
                break;
            default:
                break;
        }
        return penalty;
    }

    @Override
    public int getMovementMods(PlanetaryConditions conditions, Entity entity) {
        int mod = 0;

        // weather mods are calculated based on conditional effects ie extreme temperatures, wind

        // wind mods
        switch (conditions.getWind()) {
            case Wind.LIGHT_GALE:
                if (!(entity instanceof BattleArmor) && entity.getMovementMode().isJumpOrLegInfantry()) {
                    mod -= 1;
                }
                break;
            case Wind.MOD_GALE:
                if (entity.isConventionalInfantry()) {
                    mod -= 1;
                }
                break;
            case Wind.STRONG_GALE:
            case Wind.STORM:
                if (entity instanceof BattleArmor) {
                    mod -= 1;
                } else if (entity instanceof Infantry) {
                    mod -= 2;
                }
                break;
            case Wind.TORNADO_F1_TO_F3:
                if (entity.isAirborne()) {
                    mod -= 1;
                } else {
                    mod -= 2;
                }
                break;
            default:
        }

        // atmospheric pressure mods
        switch (conditions.getAtmosphere()) {
            case Atmosphere.THIN:
                if (entity.getMovementMode().isHoverVTOLOrWiGE()) {
                    mod -= 2;
                }
                break;
            case Atmosphere.HIGH:
            case Atmosphere.VERY_HIGH:
                if (entity.getMovementMode().isHoverVTOLOrWiGE()) {
                    mod += 1;
                }
                break;
            default:
        }

        // temperature difference
        boolean InfantryNotXCT = entity instanceof ConvInfantry infantry && !infantry.isXCT();
        if ((entity instanceof Tank) || InfantryNotXCT || (entity instanceof ProtoMek)) {
            mod -= Math.abs(conditions.getTemperatureDifference(50, -30));
        }

        return mod;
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

    @Override
    public int getLightHitPenalty(Light light, boolean isWeapon) {
        int penalty = 0;
        if (isWeapon) {
            if (light.isDusk()) {
                penalty = 1;
            } else if (light.isFullMoonOrGlare()) {
                penalty = 2;
            } else if (light.isMoonless() || light.isSolarFlare() || light.isPitchBack()) {
                penalty = 3;
            }
        } else {
            if (light.isDusk()) {
                penalty = 1;
            } else if (light.isFullMoonOrGlare()) {
                penalty = 2;
            } else if (light.isMoonless() || light.isSolarFlare() || light.isPitchBack()) {
                penalty = 3;
            }
        }
        return penalty;
    }
}
