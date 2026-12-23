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

import android.content.Context;

import com.paddlesandbugs.dahdidahdit.TestingUtils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

public class ListRandomWordTextGeneratorTest extends AbstractTextGeneratorTest {

    public static final int CHARS_TO_PULL = 20000;

    private Context context;
    private Stopwords stopwords;


    @BeforeEach
    public void setup() {
        context = TestingUtils.createContextMock();
        stopwords = Mockito.mock(Stopwords.class);
    }



    @Test
    public void testGenerateFromResources1() {
        ListRandomWordTextGenerator sut = new ListRandomWordTextGenerator(context, stopwords, 3);
        sut.setWordLengthMax(6);

        String res = TextTestUtils.pullString(sut, CHARS_TO_PULL);
        Set<String> uniqueWords = TextTestUtils.uniqueWords(res);

        Assertions.assertEquals(3, uniqueWords.size());
        uniqueWords.forEach(word -> Assertions.assertTrue(word.endsWith("1")));
    }


    @Test
    public void testGenerateFromResources2() {
        ListRandomWordTextGenerator sut = new ListRandomWordTextGenerator(context, stopwords, 7);
        sut.setWordLengthMax(6);

        String res = TextTestUtils.pullString(sut, CHARS_TO_PULL);
        Set<String> uniqueWords = TextTestUtils.uniqueWords(res);

        Assertions.assertEquals(7, uniqueWords.size());
        AtomicBoolean found1 = new AtomicBoolean();
        AtomicBoolean found2 = new AtomicBoolean();
        uniqueWords.forEach(word -> {
            if (word.endsWith("1")) {
                found1.set(true);
            }
            if (word.endsWith("2")) {
                found2.set(true);
            }

        });
        Assertions.assertTrue(found1.get());
        Assertions.assertTrue(found2.get());
    }


    @Test
    public void testGenerateFromStream() {
        ListRandomWordTextGenerator sut = new ListRandomWordTextGenerator(context, stopwords, Stream.of("a", "b", "c", "d", "e"));

        String res = TextTestUtils.pullString(sut, CHARS_TO_PULL);
        Set<String> uniqueWords = TextTestUtils.uniqueWords(res);

        // Test that all words are used
        Assertions.assertEquals(5, uniqueWords.size());
        Assertions.assertTrue(uniqueWords.contains("a"));
        Assertions.assertTrue(uniqueWords.contains("b"));
        Assertions.assertTrue(uniqueWords.contains("c"));
        Assertions.assertTrue(uniqueWords.contains("d"));
        Assertions.assertTrue(uniqueWords.contains("e"));

        // Test that words occur in sequences other than that in the input stream
        Assertions.assertTrue(res.contains("a c"));
        Assertions.assertTrue(res.contains("a d"));
        Assertions.assertTrue(res.contains("b a"));
        Assertions.assertTrue(res.contains("d a"));
        Assertions.assertTrue(res.contains("a b"));
    }


    @Test
    public void testGeneratorFromStreamWithMax1() {
        ListRandomWordTextGenerator sut = new ListRandomWordTextGenerator(context, stopwords, Stream.of("a", "b", "c", "d", "e"), 2, 5);

        String res = TextTestUtils.pullString(sut, CHARS_TO_PULL);
        Set<String> uniqueWords = TextTestUtils.uniqueWords(res);

        // Test that all of the 2 words are used
        Assertions.assertEquals(2, uniqueWords.size());
    }


    @Test
    public void testGeneratorFromStreamWithMax1a() {

        Set<Set<String>> sets = new HashSet<>();
        for (int i = 0; (i < 150); i += 1) {
            ListRandomWordTextGenerator sut = new ListRandomWordTextGenerator(context, stopwords, Stream.of("a", "b", "c", "d", "e"), 2, 5);
            final String str = TextTestUtils.pullString(sut, 100);
            Set<String> uniqueWords = TextTestUtils.uniqueWords(str);
            sets.add(uniqueWords);
        }
        // Test that we get different sets out of this when we run the generator multiple times.
        Assertions.assertNotEquals(1, sets.size());

        Set<String> charsSeen = new HashSet<>();
        for (Set<String> set : sets) {
            set.stream().forEach(c -> charsSeen.add(c));
        }

        Assertions.assertEquals(5, charsSeen.size());
    }

}