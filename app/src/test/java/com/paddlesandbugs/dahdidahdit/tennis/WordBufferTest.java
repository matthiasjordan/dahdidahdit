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

package com.paddlesandbugs.dahdidahdit.tennis;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class WordBufferTest {


    @Test
    public void test1() {
        WordBuffer sut = new WordBuffer("cq de dl4mat");

        Assertions.assertEquals(true, sut.matches("cq de #"));
        Assertions.assertEquals("dl4mat", sut.getMatch());
        Assertions.assertEquals(true, !sut.getMatch().equals("dl4ma"));
        Assertions.assertEquals(false, sut.matches("cq de foo"));
        Assertions.assertEquals(false, sut.matches("cq cq de #"));
        Assertions.assertEquals(null, sut.getMatch());
        Assertions.assertEquals(false, sut.matches("fo1o de dl4mat"));
    }


    @Test
    public void test2() {
        WordBuffer sut = new WordBuffer("hallo hallo");

        Assertions.assertEquals(true, sut.matches("# #"));
        Assertions.assertEquals("hallo", sut.getMatch());
        Assertions.assertEquals(true, sut.matches("hallo #"));
        Assertions.assertEquals("hallo", sut.getMatch());
        Assertions.assertEquals(false, sut.matches("foo #"));
        Assertions.assertEquals(null, sut.getMatch());
        Assertions.assertEquals(false, sut.matches("cq de #"));
        Assertions.assertEquals(null, sut.getMatch());
        Assertions.assertEquals(false, sut.matches("cq de foo"));
        Assertions.assertEquals(false, sut.matches("cq cq de #"));
        Assertions.assertEquals(false, sut.matches("fo1o de dl4mat"));
    }


    @Test
    public void test3() {
        WordBuffer sut = new WordBuffer("foo de hallo hallo");

        Assertions.assertEquals(true, sut.matches("#1 de #2 #2"));
        Assertions.assertEquals("foo", sut.getMatch("1"));
        Assertions.assertEquals("hallo", sut.getMatch("2"));

        Assertions.assertEquals(true, sut.matches("hallo #1"));
        Assertions.assertEquals("hallo", sut.getMatch("1"));
    }


    @Test
    public void test4() {
        WordBuffer sut = new WordBuffer("foo de hallo hallox");

        Assertions.assertEquals(false, sut.matches("#1 de #2 #2"));
        Assertions.assertEquals(null, sut.getMatch("1"));
        Assertions.assertEquals(null, sut.getMatch("2"));

        Assertions.assertEquals(true, sut.matches("hallo #1"));
        Assertions.assertEquals("hallox", sut.getMatch("1"));
    }

    @Test
    public void test5() {
        WordBuffer sut = new WordBuffer("foo de hallo hallo");

        Assertions.assertEquals(true, sut.matches("#us de #dx #dx"));
        Assertions.assertEquals("foo", sut.getMatch("us"));
        Assertions.assertEquals("hallo", sut.getMatch("dx"));
        Assertions.assertEquals("foo de hallo hallo", sut.getFullPatternMatch());


        Assertions.assertEquals(true, sut.matches("hallo #1"));
        Assertions.assertEquals("hallo", sut.getMatch("1"));
    }


    @Test
    public void testAddWord() {
        WordBuffer sut = new WordBuffer("");

        sut.addWord("hallo");

        Assertions.assertEquals("hallo", sut.get());

        sut.addWord("word");

        Assertions.assertEquals("hallo word", sut.get());

        sut.addWord("three");

        Assertions.assertEquals("hallo word three", sut.get());

    }
}
