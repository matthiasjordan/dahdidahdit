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

package com.paddlesandbugs.dahdidahdit.settings;

import static com.paddlesandbugs.dahdidahdit.settings.CustomCharacterPreference.CustomCharacter.AllowedCharsFilter.filter_inner;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


import com.paddlesandbugs.dahdidahdit.settings.CustomCharacterPreference.CustomCharacter.AllowedCharsFilter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

public class CustomCharacterPreferenceTest {

    /********************************************************************
     * toString(String, String)
     */

    @Test
    public void testToString1() {
        final String res = CustomCharacterPreference.toString("a", "b");
        assertEquals("a\rb", res);
    }


    @Test
    public void testToString2() {
        final String res = CustomCharacterPreference.toString("a", "");
        assertNull(res);
    }


    @Test
    public void testToString3() {
        final String res = CustomCharacterPreference.toString("", "b");
        assertNull(res);
    }


    @Test
    public void testToString4() {
        final String res = CustomCharacterPreference.toString("", "");
        assertNull(res);
    }


    @Test
    public void testToString5a() {
        final String res = CustomCharacterPreference.toString("", " ");
        assertNull(res);
    }


    @Test
    public void testToString5b() {
        final String res = CustomCharacterPreference.toString(" ", "");
        assertNull(res);
    }


    @Test
    public void testToString5() {
        final String res = CustomCharacterPreference.toString(null, null);
        assertNull(res);
    }


    /********************************************************************
     * fromString(String)
     */


    @Test
    public void testfromString1() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString("a\rb");
        assertEquals("a", res.character);
        assertEquals("b", res.morseCode);
    }


    @Test
    public void testfromString2() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString("a\r");
        assertNull(res);
    }


    @Test
    public void testfromString3() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString("\rb");
        assertNull(res);
    }


    @Test
    public void testfromString4() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString("\r");
        assertNull(res);
    }


    @Test
    public void testfromString5() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString("");
        assertNull(res);
    }


    @Test
    public void testfromString6() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString(" ");
        assertNull(res);
    }


    @Test
    public void testfromString7() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString(" \r ");
        assertNull(res);
    }


    @Test
    public void testfromString8() {
        final CustomCharacterPreference.CustomCharacterDTO res = CustomCharacterPreference.fromString("a");
        assertNull(res);
    }


    /********************************************************************
     * persistedStringToList
     */

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    public void testPersistedStringToList_empties(String value) {
        List<CustomCharacterPreference.CustomCharacterDTO> res = CustomCharacterPreference.persistedStringToList(value);
        assertEquals(List.of(), res);
    }


    @Test
    public void testPersistedStringToList_1() {

        List<CustomCharacterPreference.CustomCharacterDTO> res = CustomCharacterPreference.persistedStringToList("a\rb");
        assertEquals(List.of(getDTO("a", "b")), res);
    }


    @Test
    public void testPersistedStringToList_2() {

        List<CustomCharacterPreference.CustomCharacterDTO> res = CustomCharacterPreference.persistedStringToList("a\rb");
        assertEquals(List.of(getDTO("a", "b")), res);
    }


    /********************************************************************
     * listToPersistedString
     */

    @ParameterizedTest
    @NullAndEmptySource
    public void testListToPersistedString_empties(List<CustomCharacterPreference.CustomCharacterDTO> value) {
        String res = CustomCharacterPreference.listToPersistedString(value);
        assertEquals("", res);
    }


    @Test
    public void testListToPersistedString_1() {
        List<CustomCharacterPreference.CustomCharacterDTO> value = List.of(getDTO("a", "b"));
        String res = CustomCharacterPreference.listToPersistedString(value);
        assertEquals("a\rb", res);
    }


    @Test
    public void testListToPersistedString_2() {
        List<CustomCharacterPreference.CustomCharacterDTO> value = List.of(getDTO("a1", "b1"), getDTO("a2", "b2"));
        String res = CustomCharacterPreference.listToPersistedString(value);
        assertEquals("a1\rb1\na2\rb2", res);
    }


    @Test
    public void testListToPersistedString_roundtrip1() {
        List<CustomCharacterPreference.CustomCharacterDTO> in = List.of(//
                getDTO("a", ".-"),//
                getDTO("ä", ".-.-"),//
                getDTO("<sos>", "...---..."),//
                getDTO("<ch>", "----")//
        );
        String tmp = CustomCharacterPreference.listToPersistedString(in);
        List<CustomCharacterPreference.CustomCharacterDTO> out = CustomCharacterPreference.persistedStringToList(tmp);
        assertEquals(in, out);
    }


    @Test
    public void testListToPersistedString_roundtrip_empty() {
        final String in = "a\r.-\nä\r.-.-";
        List<CustomCharacterPreference.CustomCharacterDTO> tmp = CustomCharacterPreference.persistedStringToList(in);
        String out = CustomCharacterPreference.listToPersistedString(tmp);
        assertEquals(in, out);
    }


    @Test
    public void testListToPersistedString_roundtrip_1() {
        final String in = "";
        List<CustomCharacterPreference.CustomCharacterDTO> tmp = CustomCharacterPreference.persistedStringToList(in);
        String out = CustomCharacterPreference.listToPersistedString(tmp);
        assertEquals(in, out);
    }


    private static CustomCharacterPreference.CustomCharacterDTO getDTO(String character, String morseCode) {
        CustomCharacterPreference.CustomCharacterDTO d = new CustomCharacterPreference.CustomCharacterDTO();
        d.character = character;
        d.morseCode = morseCode;
        return d;
    }


    /********************************************************************
     * listToPersistedString
     */

    @ParameterizedTest
    @ValueSource(strings = {"", "a", "ä", "á", "人", "<", "<a", "<ab", "<ab>", "<abc>"})
    public void testAllowedCharsPattern_okay(String str) {
        assertTrue(AllowedCharsFilter.pattern.matcher(str).matches());
    }


    @ParameterizedTest
    @ValueSource(strings = {" ", "dac", "ab", "ab>", "ab> ", "ab>a", "<ab>a", ">", ">a", "<>", "<a>"})
    public void testAllowedCharsPattern_notOkay(String str) {
        assertFalse(AllowedCharsFilter.pattern.matcher(str).matches());
    }


    @Test
    public void testAllowedCharsFilterInsert_okay() {
        assertEquals(null, filter_inner("a", 0, 1, "", 0, 0)); // append a - okay
        assertEquals(null, filter_inner("<", 0, 1, "a", 0, 0)); // prepend < - yes
        assertEquals(null, filter_inner("c", 0, 1, "<a", 2, 2)); // append c - yes
        assertEquals(null, filter_inner("d", 0, 1, "<ac", 1, 1)); // insert d after < - yes
        assertEquals(null, filter_inner(">", 0, 1, "<ac", 3, 3)); // insert > after c - yes
    }


    @Test
    public void testAllowedCharsFilterInsert_notOkay() {
        assertEquals("", filter_inner("b", 0, 1, "a", 1, 1)); // append b - nope
        assertEquals("", filter_inner("a", 0, 1, "<a>", 3, 3)); // insert a after > - nope
    }


    @Test
    public void testAllowedCharsFilterDelete_okay() {
        assertEquals(null, filter_inner("", 0, 0, "<dac", 2, 3)); // delete a - yes
    }


    @Test
    public void testAllowedCharsFilterDelete_notOkay() {
        assertEquals("<", filter_inner("", 0, 0, "<dac", 0, 1)); // delete < - nope
    }
}
