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

package com.paddlesandbugs.dahdidahdit.copytrainer;

import com.paddlesandbugs.dahdidahdit.MorseCode;

import java.util.List;

public abstract class AbstractLearningSequence implements LearningSequence {


    private final List<MorseCode.CharacterList> KOCH_SEQUENCE = createList();

    private final int KOCH_SEQUENCE_MAX = KOCH_SEQUENCE.size() - 1;


    protected abstract List<MorseCode.CharacterList> createList();


    protected void add(MorseCode morse, List<MorseCode.CharacterList> list, String... ss) {
        MorseCode.CharacterList l = new MorseCode.MutableCharacterList();
        for (String s : ss) {
            l.add(morse.get(s));
        }
        list.add(new MorseCode.UnmodifiableCharacterList(l));
    }


    @Override
    public MorseCode.CharacterList getChar(int lvl) {
        lvl = Math.min(lvl, KOCH_SEQUENCE_MAX);
        return new MorseCode.MutableCharacterList(KOCH_SEQUENCE.get(lvl));
    }


    @Override
    public int getMax() {
        return KOCH_SEQUENCE_MAX;
    }


    @Override
    public abstract String getPrefsKeyInfix();

}
