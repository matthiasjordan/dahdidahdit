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

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class CompressedIntSetTest {

    @Test
    public void test() {
        CompressedIntSet sut = new CompressedIntSet();

        sut.add(1);

        assertEquals("[(1, 1)]", sut.toString());
        sut.add(2);
        assertEquals("[(1, 2)]", sut.toString());
        sut.add(3);
        assertEquals("[(1, 3)]", sut.toString());

        sut.add(5);
        assertEquals("[(1, 3), (5, 5)]", sut.toString());

        sut.add(7);
        assertEquals("[(1, 3), (5, 5), (7, 7)]", sut.toString());

        sut.add(6);
        assertEquals("[(1, 3), (5, 7)]", sut.toString());
        sut.add(4);
        assertEquals("[(1, 7)]", sut.toString());
    }


    @Test
    public void testContains() {
        CompressedIntSet sut = new CompressedIntSet();

        sut.add(1);
        sut.add(2);
        sut.add(3);
        sut.add(5);
        assertTrue(sut.contains(1));
        assertTrue(sut.contains(2));
        assertTrue(sut.contains(3));
        assertFalse(sut.contains(4));
        assertTrue(sut.contains(5));
        assertFalse(sut.contains(6));
        assertFalse(sut.contains(7));
    }


    @Test
    public void testClear() {
        CompressedIntSet sut = new CompressedIntSet();

        sut.add(1);
        sut.add(2);
        sut.add(3);
        sut.add(5);
        sut.clear();

        assertFalse(sut.contains(1));
        assertFalse(sut.contains(2));
        assertFalse(sut.contains(3));
        assertFalse(sut.contains(4));
        assertFalse(sut.contains(5));
        assertFalse(sut.contains(6));
        assertFalse(sut.contains(7));
    }


    @Test
    public void testAsString() {
        CompressedIntSet sut = new CompressedIntSet();

        assertEquals("", sut.asString());

        sut.add(1);
        sut.add(2);
        sut.add(3);
        sut.add(5);

        assertEquals("1;3|5", sut.asString());

        sut.add(4);

        assertEquals("1;5", sut.asString());
    }


    @Test
    public void testFromString() {
        assertEquals("[]", CompressedIntSet.fromString("").toString());
        assertEquals("[(1, 5), (7, 7), (9, 109)]", CompressedIntSet.fromString("1;5|7|9;109").toString());
    }


    @Test
    public void randomizedSerializationTest() {
        Random r = new Random();

        for (int i = 0; (i < 1000); i++) {
            CompressedIntSet sut = new CompressedIntSet();
            Set<Integer> control = new HashSet<>();
            int max = Integer.MIN_VALUE;

            int count = r.nextInt(1000) + 1;
            int spread = r.nextInt(10) + 1;
            for (int j = 0; (j < count); j++) {
                int num = r.nextInt(count * spread);
                sut.add(num);
                control.add(num);

                if (num > max) {
                    max = num;
                }
            }

            String str = sut.asString();
            CompressedIntSet sut2 = CompressedIntSet.fromString(str);

            for (int controlI : control) {
                assertTrue(sut.contains(controlI));
                assertTrue(sut2.contains(controlI));
            }

            for (int rr = 0; (rr < max); rr++) {
                int rand = r.nextInt(max);
                assertEquals(control.contains(rand), sut.contains(rand));
                assertEquals(control.contains(rand), sut2.contains(rand));
            }

        }
    }
}
