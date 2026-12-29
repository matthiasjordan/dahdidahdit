/****************************************************************************
 Dahdidahdit - an Android Morse trainer
 Copyright (C) 2021-2025 Matthias Jordan <matthias@paddlesandbugs.com>

 This program is free software: you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation, either version 3 of the License, or
 (at your option) any later version.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with this program.  If not, see <https://www.gnu.org/licenses/>.
 ****************************************************************************/

package com.paddlesandbugs.dahdidahdit.base;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyString;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.paddlesandbugs.dahdidahdit.TestingUtils;
import com.paddlesandbugs.dahdidahdit.copytrainer.CopyTrainerLearningStrategy;
import com.paddlesandbugs.dahdidahdit.copytrainer.CopyTrainerParams;
import com.paddlesandbugs.dahdidahdit.copytrainer.CopyTrainerParamsFaded;
import com.paddlesandbugs.dahdidahdit.params.Field;
import com.paddlesandbugs.dahdidahdit.params.GeneralParameters;
import com.paddlesandbugs.dahdidahdit.params.ParameterFader;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.concurrent.atomic.AtomicReference;

public class DefaultLearningStrategyTest {

    private static final Context context = TestingUtils.createContextMock();


    @Test
    public void test3() {
        SharedPreferences.Editor ed = Mockito.mock(SharedPreferences.Editor.class);
        Mockito.when(ed.putString(anyString(), anyString())).thenReturn(ed);
        SharedPreferences sp = Mockito.mock(SharedPreferences.class);
        Mockito.when(sp.getString(anyString(), anyString())).thenReturn("", "W -1;W -1;W -1;W -1", "W -1;W -1;W -1;W -1", "W -1;W -1;W -1;W -1", "W -1;W -1;W -1");
        Mockito.when(sp.edit()).thenReturn(ed);

        CopyTrainerParams pf = createParams();

        DefaultLearningStrategy sut = new CopyTrainerLearningStrategy(context, sp) {
            @Override
            protected GeneralParameters getParameters() {
                return pf;
            }
        };

        sut.applyTempLearningEaseAdjustments(pf.current());

        // Nothing really happened
        assertEquals(16, pf.current().getEffWPM());

        // Progress!
        sut.handleLearningProgress(pf.current(), new ParameterFader.FadeStep(Field.KOCH_LEVEL, 1));

        Mockito.verify(ed).putString("copytrainer_temp_learning_ease", "W -1;W -1;W -1;W -1");

        // Next session
        CopyTrainerParamsFaded pf1 = createParamsFaded();
        sut.applyTempLearningEaseAdjustments(pf1);
        assertEquals(16 - LearningEase.FARNSWORTH_REDUCE_AMOUNT, pf1.getEffWPM());

        CopyTrainerParamsFaded pf2 = createParamsFaded();
        sut.applyTempLearningEaseAdjustments(pf2);
        assertEquals(16 - LearningEase.FARNSWORTH_REDUCE_AMOUNT, pf2.getEffWPM());

        sut.reduceTempLearningEaseAdjustments();

        Mockito.verify(ed).putString("copytrainer_temp_learning_ease", "W -1;W -1;W -1");

        CopyTrainerParamsFaded pf3 = createParamsFaded();
        sut.applyTempLearningEaseAdjustments(pf3);
        assertEquals(16 - LearningEase.FARNSWORTH_REDUCE_AMOUNT + 1, pf3.getEffWPM());

        CopyTrainerParamsFaded pf4 = createParamsFaded();
        sut.applyTempLearningEaseAdjustments(pf4);
        assertEquals(16 - LearningEase.FARNSWORTH_REDUCE_AMOUNT + 1, pf4.getEffWPM());

    }


    public CopyTrainerParamsFaded createParamsFaded() {
        CopyTrainerParamsFaded pf = new CopyTrainerParamsFaded(context, "");
        pf.setWPM(16); // We need this only for the internal invariant of the fader config
        pf.setEffWPM(16);
        return pf;
    }


    public CopyTrainerParams createParams() {
        CopyTrainerParams p = new CopyTrainerParams(context);
        p.current().setWPM(16); // We need this only for the internal invariant of the fader config
        p.current().setEffWPM(16);
        return p;
    }


    @Test
    public void testNumOfGoodSessions_none_noFader__3() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(3, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }

    @Test
    public void testNumOfGoodSessions_oneGoodOnly_noFader__3() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("L", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(2, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }

    @Test
    public void testNumOfGoodSessions_twoGoodOnly_noFader__3() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LL", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(1, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }

    @Test
    public void testNumOfGoodSessions_threeGoodOnly_noFader__3() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LLL", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(0, sut.getNumOfGoodSessionsUntilNextLevel());
        assertTrue(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allGood_noFader__0() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LLLLLLL", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(0, sut.getNumOfGoodSessionsUntilNextLevel());
        assertTrue(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }

    @Test
    public void testNumOfGoodSessions_threeGoodSomeMedium_noFader__0() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LMMMMMMLL", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(0, sut.getNumOfGoodSessionsUntilNextLevel());
        assertTrue(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_lastOneBad_noFader__10() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LLLH", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(10, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_lastOneBad_fiveFaders__10() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LLLH", "W -1;W -1;W -1;W -1;W -1");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(10, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allMediumLastOneGood_noFader__2() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("MMMMML", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(2, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allMediumLastOneGood_oneFader__2() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("MMMMML", "W -1");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(2, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allMediumLastOneGood_twoFaders__2() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("MMMMML", "W -1;W -1");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(2, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allMediumLastOneGood_threeFaders__3() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("MMMMML", "W -1;W -1;W -1");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(3, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allGood_oneFader__2() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LLLLLLL", "W -1");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(1, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allGood_twoFaders__2() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("LLLLLLL", "W -1;W -1");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(2, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @Test
    public void testNumOfGoodSessions_allBad_noFader__10() {
        // GIVEN
        SharedPreferences sp = getMockedPrefs("HHHHHHHHH", "");
        DefaultLearningStrategy sut = getTestableDefaultLearningStrategy(sp);

        // WHEN/THEN
        assertEquals(10, sut.getNumOfGoodSessionsUntilNextLevel());
        assertFalse(sut.isNextLevelWarranted(sut.getMistakeMap()));
    }


    @NonNull
    private DefaultLearningStrategy getTestableDefaultLearningStrategy(SharedPreferences sp) {
        CopyTrainerParams pf = createParams();

        DefaultLearningStrategy sut = new CopyTrainerLearningStrategy(context, sp) {

            @Override
            protected GeneralParameters getParameters() {
                return pf;
            }
        };
        return sut;
    }


    @NonNull
    private static SharedPreferences getMockedPrefs(String learning, String tmpEase) {
        AtomicReference<String> value = new AtomicReference<>(learning);
        SharedPreferences.Editor ed = Mockito.mock(SharedPreferences.Editor.class);
        Mockito.when(ed.putString(anyString(), anyString())).then(new Answer<SharedPreferences.Editor>() {


            @Override
            public SharedPreferences.Editor answer(InvocationOnMock invocation) throws Throwable {
                value.set(invocation.getArgument(0));
                return ed;
            }
        });
        SharedPreferences sp = Mockito.mock(SharedPreferences.class);
        Mockito.when(sp.getString(eq("copytrainer_" + AbstractLearningStrategy.LEARNING_KEY), anyString())).thenReturn(value.get());
        Mockito.when(sp.getString(eq("copytrainer_" + DefaultLearningStrategy.TEMP_LEARNING_EASE_FADER_KEY), anyString())).thenReturn(tmpEase);
        Mockito.when(sp.edit()).thenReturn(ed);
        return sp;
    }
}
