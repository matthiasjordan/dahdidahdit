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

import android.content.Context;

import com.paddlesandbugs.dahdidahdit.Distribution;
import com.paddlesandbugs.dahdidahdit.MorseCode;
import com.paddlesandbugs.dahdidahdit.TestingUtils;
import com.paddlesandbugs.dahdidahdit.copytrainer.CopyTrainer;
import com.paddlesandbugs.dahdidahdit.copytrainer.CopyTrainerParamsFaded;
import com.paddlesandbugs.dahdidahdit.copytrainer.KochSequence;
import com.paddlesandbugs.dahdidahdit.copytrainer.TextGeneratorFactory;
import com.paddlesandbugs.dahdidahdit.text.RandomTextGenerator;
import com.paddlesandbugs.dahdidahdit.text.TextTestUtils;

import org.junit.jupiter.api.Test;

import java.util.Map;

public class ConstantDistributionFunctionTest {

    public static final CopyTrainer TRAINER = new CopyTrainer(null, new KochSequence(), null);

    private static final Context context = TestingUtils.createContextMock();


    public TextGeneratorFactory.DistributionFunction getConstantDistributionFunction(int koch, int sessions) {
        CopyTrainerParamsFaded pf = new CopyTrainerParamsFaded(context, "");
        pf.setKochLevel(koch);
        return new DefaultLearningStrategy.ConstantDistributionFunction(pf, TRAINER, sessions);
    }


    @Test
    public void test1a() {
        Distribution<MorseCode.CharacterData> base = RandomTextGenerator.createKochTextDistribution(TRAINER, 9);

        TextGeneratorFactory.DistributionFunction df = getConstantDistributionFunction(9, 0);
        base = df.applyWeights(base);

        System.out.println(base);

        Map<MorseCode.CharacterData, Double> res = TextTestUtils.runMonteCarlo(base.compile());
        System.out.println(res);

        final MorseCode sut = MorseCode.getInstance();
        final Double lCount = res.get(sut.get("l"));
        final Double tCount = res.get(sut.get("t"));
        final Double pCount = res.get(sut.get("p"));
        final Double uCount = res.get(sut.get("u"));
        final Double kCount = res.get(sut.get("k"));

        assertEquals(10.0d, lCount / kCount, 1.0d, "lk");
        assertEquals(1, uCount / kCount, 1.0d, "uk");
        assertEquals(4, lCount / pCount, 1.0d, "lp");
        assertEquals(2, tCount / pCount, 1.0d, "tp");
        assertEquals(2, lCount / tCount, 1.0d, "lt");
    }


    @Test
    public void test1b() {
        Distribution<MorseCode.CharacterData> base = RandomTextGenerator.createKochTextDistribution(TRAINER, 9);

        TextGeneratorFactory.DistributionFunction df = getConstantDistributionFunction(9, 1);
        base = df.applyWeights(base);

        System.out.println(base);

        Map<MorseCode.CharacterData, Double> res = TextTestUtils.runMonteCarlo(base.compile());
        System.out.println(res);

        final MorseCode sut = MorseCode.getInstance();
        final Double lCount = res.get(sut.get("l"));
        final Double tCount = res.get(sut.get("t"));
        final Double pCount = res.get(sut.get("p"));
        final Double uCount = res.get(sut.get("u"));
        final Double kCount = res.get(sut.get("k"));

        assertEquals(9, lCount / kCount, 0.5d, "lk");
        assertEquals(1, uCount / kCount, 0.5d, "uk");
        assertEquals(4, lCount / pCount, 0.5d, "lp");
        assertEquals(2, tCount / pCount, 0.5d, "tp");
        assertEquals(2, lCount / tCount, 0.5d, "lt");
    }


    @Test
    public void test2() {
        Distribution<MorseCode.CharacterData> base = RandomTextGenerator.createKochTextDistribution(TRAINER, 9);

        /*
         * Koch level 3, so we expect characters k, m, u, r with r being the most frequent one.
         */
        TextGeneratorFactory.DistributionFunction df = getConstantDistributionFunction(2, 0);
        df.applyWeights(base);

        System.out.println(base);

        Map<MorseCode.CharacterData, Double> res = TextTestUtils.runMonteCarlo(base.compile());
        System.out.println(res);

        final MorseCode sut = MorseCode.getInstance();
        final Double rCount = res.get(sut.get("r"));
        final Double uCount = res.get(sut.get("u"));
        final Double mCount = res.get(sut.get("m"));
        final Double kCount = res.get(sut.get("k"));

        final double delta = 0.5d;
        assertEquals(2, mCount / kCount, delta, "mk");
        assertEquals(2, rCount / uCount, delta, "ru");
        assertEquals(4, rCount / mCount, delta, "rm");
        assertEquals(8, rCount / kCount, delta, "rk");
    }

}
