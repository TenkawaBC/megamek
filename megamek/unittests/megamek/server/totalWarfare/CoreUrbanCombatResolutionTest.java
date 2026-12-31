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
package megamek.server.totalWarfare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Vector;

import megamek.common.GameBoardTestCase;
import megamek.common.HitData;
import megamek.common.Player;
import megamek.common.Report;
import megamek.common.board.Board;
import megamek.common.board.Coords;
import megamek.common.equipment.EquipmentType;
import megamek.common.game.Game;
import megamek.common.net.packets.Packet;
import megamek.common.rolls.Roll;
import megamek.common.rules.RulesManager;
import megamek.common.rules.core.CoreRulesManager;
import megamek.common.units.BipedMek;
import megamek.common.units.Entity;
import megamek.common.units.EntityMovementType;
import megamek.common.units.EntityWeightClass;
import megamek.common.units.IBuilding;
import megamek.common.units.Mek;
import megamek.common.units.Terrains;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/** Server resolution of Core forced entry, roof support and civilian buildings. */
class CoreUrbanCombatResolutionTest extends GameBoardTestCase {

    private static final Coords OUTSIDE = new Coords(0, 0);
    private static final Coords INSIDE = new Coords(0, 1);

    static {
        initializeBoard("CORE_MEDIUM", """
              size 1 2
              hex 0101 0 "" ""
              hex 0102 0 "building:2;bldg_elev:4;bldg_cf:40" ""
              end""");
        initializeBoard("CORE_CIVILIAN", """
              size 1 2
              hex 0101 0 "" ""
              hex 0102 0 "building:1;bldg_elev:2;bldg_cf:15;core_building_class:1" ""
              end""");
    }

    private RulesManager previousRules;
    private TWGameManager gameManager;
    private Game game;
    private Board board;

    @BeforeAll
    static void beforeAll() {
        EquipmentType.initializeTypes();
    }

    @BeforeEach
    void beforeEach() {
        previousRules = Game.rulesManager;
    }

    @AfterEach
    void afterEach() {
        Game.rulesManager = previousRules;
    }

    private void setUp(String boardName) {
        gameManager = Mockito.spy(new TWGameManager());
        Mockito.doNothing().when(gameManager).send(any(Packet.class));
        Mockito.doNothing().when(gameManager).sendChangedHex(any(Coords.class), any(int.class));
        Mockito.doNothing().when(gameManager).entityUpdate(any(int.class));
        Mockito.doNothing().when(gameManager).sendChangedBuildings(any());
        doReturn(new Vector<Report>()).when(gameManager)
              .damageEntity(any(Entity.class), any(HitData.class), anyInt());
        doReturn(new Vector<Report>()).when(gameManager)
              .doEntityFallsInto(any(Entity.class), any(Coords.class), any(), anyBoolean());
        game = gameManager.getGame();
        game.addPlayer(0, new Player(0, "Test"));
        board = getBoard(boardName);
        game.setBoard(board);
        Game.rulesManager = new CoreRulesManager();
    }

    private Mek addMek(int weightClass) {
        Mek mek = new BipedMek();
        mek.setOwner(game.getPlayer(0));
        // 30, 50 and 100 tons for light, medium and assault
        mek.setWeight((weightClass == EntityWeightClass.WEIGHT_LIGHT) ? 30
              : (weightClass == EntityWeightClass.WEIGHT_MEDIUM) ? 50 : 100);
        mek.setId(game.getNextEntityId());
        game.addEntity(mek);
        mek.setPosition(OUTSIDE);
        mek.setElevation(0);
        return mek;
    }

    private IBuilding building() {
        return board.getBuildingAt(INSIDE);
    }

    private void entryRoll(int marginOfFailure) {
        doReturn(marginOfFailure).when(gameManager).doSkillCheckWhileMoving(any(Entity.class), anyInt(),
              any(Coords.class), any(Coords.class), any(), anyBoolean(), any());
    }

    private void destroyRoll(int value) {
        Roll roll = Mockito.mock(Roll.class);
        doReturn(value).when(roll).getIntValue();
        doReturn(roll).when(gameManager).rollDestroyCheck();
    }

    private void enter(Mek mek) {
        gameManager.passBuildingWall(mek, building(), OUTSIDE, INSIDE, 1, "", false,
              EntityMovementType.MOVE_WALK, true, new Vector<>());
    }

    @Test
    void passingForcedEntryLeavesBuildingUndamaged() {
        setUp("CORE_MEDIUM");
        Mek mek = addMek(EntityWeightClass.WEIGHT_MEDIUM);
        entryRoll(0);

        enter(mek);

        assertEquals(40, building().getCurrentCF(INSIDE));
        verify(gameManager, never()).rollDestroyCheck();
        verify(gameManager, never()).damageEntity(any(Entity.class), any(HitData.class), anyInt());
    }

    @Test
    void failedEntryAndDestroyCheckCollapsesBuildingOntoMek() {
        setUp("CORE_MEDIUM");
        Mek mek = addMek(EntityWeightClass.WEIGHT_MEDIUM);
        entryRoll(1);
        destroyRoll(9);

        enter(mek);

        assertNull(board.getBuildingAt(INSIDE));
        // Threshold 10 / 2 * (4 levels - 2 occupied) = 10 damage in 5 point groups
        ArgumentCaptor<Integer> damage = ArgumentCaptor.forClass(Integer.class);
        verify(gameManager, times(2)).damageEntity(eq(mek), any(HitData.class), damage.capture());
        assertEquals(5, damage.getValue());
    }

    @Test
    void failedDestroyCheckLeavesBuildingStanding() {
        setUp("CORE_MEDIUM");
        Mek mek = addMek(EntityWeightClass.WEIGHT_MEDIUM);
        entryRoll(1);
        destroyRoll(8);

        enter(mek);

        assertNotNull(board.getBuildingAt(INSIDE));
    }

    @Test
    void roofSupportModifierAppliesAndMekFalls() {
        setUp("CORE_MEDIUM");
        Mek mek = addMek(EntityWeightClass.WEIGHT_ASSAULT);
        mek.setElevation(4);
        // Two classes over a Medium roof: 5 + 4 meets the target of 9
        destroyRoll(5);

        gameManager.checkBuildingCollapseWhileMoving(building(), mek, INSIDE);

        assertNull(board.getBuildingAt(INSIDE));
        verify(gameManager).doEntityFallsInto(eq(mek), eq(INSIDE), any(), eq(true));
        verify(gameManager, never()).damageEntity(any(Entity.class), any(HitData.class), anyInt());
    }

    @Test
    void supportedRoofNeedsNoCheck() {
        setUp("CORE_MEDIUM");
        Mek mek = addMek(EntityWeightClass.WEIGHT_MEDIUM);
        mek.setElevation(4);

        gameManager.checkBuildingCollapseWhileMoving(building(), mek, INSIDE);

        verify(gameManager, never()).rollDestroyCheck();
        assertNotNull(board.getBuildingAt(INSIDE));
    }

    @Test
    void enteringCivilianBuildingDestroysItWithoutRubbleOrDamage() {
        setUp("CORE_CIVILIAN");
        Mek mek = addMek(EntityWeightClass.WEIGHT_LIGHT);

        enter(mek);

        assertNull(board.getBuildingAt(INSIDE));
        assertEquals(false, board.getHex(INSIDE).containsTerrain(Terrains.RUBBLE));
        verify(gameManager, never()).damageEntity(any(Entity.class), any(HitData.class), anyInt());
    }
}
