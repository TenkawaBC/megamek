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

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import megamek.common.rules.core.CoreRulesEnvironment;
import megamek.common.rules.totalwarfare.TWRulesEnvironment;
import megamek.common.planetaryConditions.PlanetaryConditions;
import megamek.common.planetaryConditions.Wind;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Simple construct-and-inherit checks for environment rule implementations. Kept concise but adopting the
 * documented test layout used elsewhere: descriptive DisplayNames and clear messages for assertions.
 */
@DisplayName("RulesEnvironment rules variants")
class RulesEnvironmentTest {

    @Test
    @DisplayName("core and total warfare environment rule instances are constructible")
    void coreAndTotalWarfareEnvironmentRulesAreConstructible() {
        CoreRulesEnvironment core = new CoreRulesEnvironment();
        TWRulesEnvironment totalWarfare = new TWRulesEnvironment();

        assertNotNull(core, "Core rules implementation should be constructible.");
        assertNotNull(totalWarfare, "Total warfare rules implementation should be constructible.");
        assertInstanceOf(RulesEnvironment.class, core, "Core rules should extend the base rules type.");
        assertInstanceOf(RulesEnvironment.class, totalWarfare, "Total warfare rules should extend the base rules type.");
    }

    @Test
    @DisplayName("planetary condition rules differ for Core and Total Warfare")
    void coreAndTotalWarfarePlanetaryConditionRulesDiffer() {
        PlanetaryConditions conditions = new PlanetaryConditions();
        conditions.setGravity(1.2f);
        conditions.setWind(Wind.MOD_GALE);

        CoreRulesEnvironment core = new CoreRulesEnvironment();
        TWRulesEnvironment totalWarfare = new TWRulesEnvironment();

        assertInstanceOf(RulesEnvironment.class, core);
        assertInstanceOf(RulesEnvironment.class, totalWarfare);
        assertEquals(1, core.getGravityPilotPenalty(conditions),
              "Core gravity outside Terran standard imposes a jumping PSR.");
        assertEquals(0, totalWarfare.getGravityPilotPenalty(conditions),
              "Legacy Total Warfare gravity used 0.5G thresholds.");

        PlanetaryConditions cold = new PlanetaryConditions();
        cold.setExtremeColdLevel(3);
        PlanetaryConditions heat = new PlanetaryConditions();
        heat.setExtremeHeatLevel(2);

        assertEquals(6, core.getExtremeColdDissipation(cold));
        assertEquals(-3, core.getExtremeTemperatureAvoidModifier(cold));
        assertEquals(4, core.getExtremeHeatBuildup(heat));
        assertEquals(2, core.getExtremeTemperatureAvoidModifier(heat));
    }
}
