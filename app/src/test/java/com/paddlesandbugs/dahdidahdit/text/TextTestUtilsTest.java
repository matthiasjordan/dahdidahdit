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

package com.paddlesandbugs.dahdidahdit.text;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;


public class TextTestUtilsTest {

    @Test
    public void testFaculty() {
        assertEquals(new BigInteger("1"), TextTestUtils.faculty(1));
        assertEquals(new BigInteger("2"), TextTestUtils.faculty(2));
        assertEquals(new BigInteger("6"), TextTestUtils.faculty(3));
        assertEquals(new BigInteger("24"), TextTestUtils.faculty(4));
        assertEquals(new BigInteger("120"), TextTestUtils.faculty(5));
        assertEquals(new BigInteger("3628800"), TextTestUtils.faculty(10));
    }


    @Test
    public void testNChooseM() {
        assertEquals(new BigInteger("1"), TextTestUtils.choose(1, 0));
        assertEquals(new BigInteger("1"), TextTestUtils.choose(5, 0));
        assertEquals(new BigInteger("1"), TextTestUtils.choose(1, 1));
        assertEquals(new BigInteger("1"), TextTestUtils.choose(5, 5));

        assertEquals(new BigInteger("6"), TextTestUtils.choose(4, 2));
        assertEquals(new BigInteger("4"), TextTestUtils.choose(4, 3));
    }


    @Test
    public void testFisher1() {
        Map<Character, Integer> test = TextTestUtils.countCharsInt("mwwwwwwwww");
        Map<Character, Integer> baseline = TextTestUtils.countCharsInt("mmmmmmmmmmmwww");
        double p = TextTestUtils.fishersExactTest(test, baseline);
        assertEquals(0.001346, p, 0.0001);
    }


    @Test
    public void testFisher2() {
        Map<Character, Integer> test = TextTestUtils.countCharsInt("aaaabbccccddde");
        Map<Character, Integer> baseline = TextTestUtils.countCharsInt("aaaabbccccddde");
        double p = TextTestUtils.fishersExactTest(test, baseline);
        System.out.println(p);
    }


    @Disabled
    @Test
    public void testGTest1() {
        Map<Character, Integer> test = TextTestUtils.countCharsInt("aaaabbccccddde");
        Map<Character, Integer> baseline = TextTestUtils.countCharsInt("aaaabbccccddde");
        TextTestUtils.GTestResult p = TextTestUtils.gTest(test, baseline);
        assertEquals(0.0d, p.g.doubleValue(), 0.1d);
    }


    @Test
    public void testGTestKnownValues1() {
        int[][] counts = new int[][]{{80, 100}, {125, 100}, {95, 100}};
        TextTestUtils.GTestResult g = TextTestUtils.gTest(counts);
        assertEquals(10.337d, g.g.doubleValue(), 0.01d);
    }


    @Test
    public void testGTestKnownValues2() {
        int[][] counts = new int[][]{{8, 10}, {13, 10}, {9, 10}};
        TextTestUtils.GTestResult g = TextTestUtils.gTest(counts);
        assertEquals(1.354d, g.g.doubleValue(), 0.01d);
    }


    @Disabled
    @Test
    public void testGTestAcceptNull_accepted() {
        Map<Character, Integer> test = TextTestUtils.countCharsInt("aaaabbccccddde");
        Map<Character, Integer> baseline = TextTestUtils.countCharsInt("aaaabbccccddde");
        assertTrue(TextTestUtils.gTestAcceptNull(test, baseline));
    }


    @Test
    public void testGTestAcceptNull_rejected() {
        Map<Character, Integer> test = TextTestUtils.countCharsInt("aaaabbccccddde");
        Map<Character, Integer> baseline = TextTestUtils.countCharsInt("aaaa");
        assertFalse(TextTestUtils.gTestAcceptNull(test, baseline));
    }


    @Test
    public void testAdjustScaleSingleRow0() {
        int[][] counts = new int[][]{{100, 200}, {50, 100}, {10, 20}, {1, 2}};
        TextTestUtils.adjustScale(counts, 0, 1.1d);
        assertArrayEquals(new int[][]{{110, 200}, {55, 100}, {11, 20}, {1, 2}}, counts);
    }


    @Test
    public void testAdjustScaleSingleRow1() {
        int[][] counts = new int[][]{{100, 200}, {50, 100}, {10, 20}, {1, 2}};
        TextTestUtils.adjustScale(counts, 1, 1.1d);
        assertArrayEquals(new int[][]{{100, 220}, {50, 110}, {10, 22}, {1, 2}}, counts);
    }


    @Test
    public void testAdjustScale1() {
        int[][] counts = new int[][]{{100, 200}, {50, 100}, {10, 20}, {1, 2}};
        TextTestUtils.adjustScale(counts);
        assertArrayEquals(new int[][]{{200, 200}, {100, 100}, {20, 20}, {2, 2}}, counts);
    }


    @Test
    public void testAdjustScale2() {
        int[][] counts = new int[][]{{100, 200}, {10, 100}, {40, 20}, {4, 2}};
        TextTestUtils.adjustScale(counts);
        assertArrayEquals(new int[][]{{209, 200}, {20, 100}, {83, 20}, {8, 2}}, counts);
        assertEquals(TextTestUtils.count(counts, 0), TextTestUtils.count(counts, 1), 2.0d);
    }


    @Test
    public void testLn() {
        final double delta = 0.0001d;
        assertEquals(0.0d, ln(BigDecimal.ONE), delta);
        assertEquals(2.30258d, ln(BigDecimal.TEN), delta);
        assertEquals(4.60517d, ln(new BigDecimal("100")), delta);
        assertEquals(0.69314d, ln(new BigDecimal("2")), delta);
    }


    private double ln(BigDecimal x) {
        return TextTestUtils.ln(x).doubleValue();
    }


    @Test
    public void testChiSquarePerc() {
        assertEquals(5.99d, TextTestUtils.chiSquareQuantile("0.95", 2).doubleValue(), 0.1d);
        assertEquals(31.41d, TextTestUtils.chiSquareQuantile("0.95", 20).doubleValue(), 0.1d);
        assertEquals(233.99d, TextTestUtils.chiSquareQuantile("0.95", 200).doubleValue(), 1.0d);
        assertEquals(553.13d, TextTestUtils.chiSquareQuantile("0.95", 500).doubleValue(), 1.0d);
    }
}
