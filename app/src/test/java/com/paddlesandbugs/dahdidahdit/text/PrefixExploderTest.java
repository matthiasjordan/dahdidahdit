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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class PrefixExploderTest {

    @Test
    public void testFindNextPrefix_Letters() {
        Assertions.assertEquals("aab", PrefixExploder.findNextPrefix("aaa"));
        Assertions.assertEquals("aac", PrefixExploder.findNextPrefix("aab"));
        Assertions.assertEquals("abb", PrefixExploder.findNextPrefix("aba"));

        // Rollover
        Assertions.assertEquals("aba", PrefixExploder.findNextPrefix("aaz"));

        // Two rollovers
        Assertions.assertEquals("baa", PrefixExploder.findNextPrefix("azz"));

        // End of line
        Assertions.assertEquals(null, PrefixExploder.findNextPrefix("zzz"));
    }

    @Test
    public void testFindNextPrefix_Numbers() {
        Assertions.assertEquals("aa2", PrefixExploder.findNextPrefix("aa1"));
        Assertions.assertEquals("aa3", PrefixExploder.findNextPrefix("aa2"));
        Assertions.assertEquals("a1b", PrefixExploder.findNextPrefix("a1a"));

        // Rollover
        Assertions.assertEquals("a2a", PrefixExploder.findNextPrefix("a1z"));
        Assertions.assertEquals("ab0", PrefixExploder.findNextPrefix("aa9"));

        // Two rollovers
        Assertions.assertEquals("2aa", PrefixExploder.findNextPrefix("1zz"));
    }


    @Test
    public void testExplode1() {
        Assertions.assertEquals(List.of("aa", "ab", "ac", "ad"), PrefixExploder.explodePrefixes("aa-ad"));
        Assertions.assertEquals(List.of("ax", "ay", "az", "ba", "bb"), PrefixExploder.explodePrefixes("ax-bb"));
        Assertions.assertEquals(List.of("4a", "4b", "4c"), PrefixExploder.explodePrefixes("4a-4c"));
        Assertions.assertEquals(List.of("y2", "y3", "y4"), PrefixExploder.explodePrefixes("y2-y4"));
        Assertions.assertEquals(List.of("y8", "y9", "z0", "z1", "z2"), PrefixExploder.explodePrefixes("y8-z2"));

        Assertions.assertEquals(List.of("Y8", "Y9", "Z0", "Z1", "Z2"), PrefixExploder.explodePrefixes("Y8-Z2"));
    }
}