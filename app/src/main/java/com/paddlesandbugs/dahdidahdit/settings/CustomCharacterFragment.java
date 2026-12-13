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

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.paddlesandbugs.dahdidahdit.MorseCode;
import com.paddlesandbugs.dahdidahdit.MorseCode.CharacterData;
import com.paddlesandbugs.dahdidahdit.R;

import java.util.ArrayList;
import java.util.List;

@Keep
public class CustomCharacterFragment extends AbstractFragmentCallingFragment {

    private static final String PREFS_KEY = "custom_chars_list";

    private ViewGroup container;


    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.prefs_customchars, rootKey);
    }


    public static void updateAdditionalMorseCodeCharsFromPrefs(Context context) {
        List<CustomCharacterPreference.CustomCharacterDTO> list = CustomCharacterPreference.getList(context, PREFS_KEY);
        ArrayList<CharacterData> cdList = new ArrayList<>();
        for (CustomCharacterPreference.CustomCharacterDTO dto : list) {
            final String character = dto.character;
            final String proSign = character.startsWith("<") ? character : null;
            final String morseCode = dto.morseCode;
            final CharacterData cd = new CharacterData(character, morseCode, proSign, 0, 0);
            cdList.add(cd);
        }
        Log.d("CCF", "Adding " + cdList + " to MorseCode");
        MorseCode.getInstance().addAdditional(cdList);
    }


    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.container = container;

        addFloatingAddButton(inflater, container);

        return super.onCreateView(inflater, container, savedInstanceState);
    }


    @Override
    public void onDestroyView() {
        removeFloatingAddButton();
        super.onDestroyView();
        updateAdditionalMorseCodeCharsFromPrefs(getContext());
    }


    private void addFloatingAddButton(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        FloatingActionButton b = inflater.inflate(R.layout.floating_add_button, container).findViewById(R.id.add_button);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomCharacterPreference p = findPreference(PREFS_KEY);
                if (p != null) {
                    p.addEmptyRow();
                }
            }
        });
    }


    private void removeFloatingAddButton() {
        View view = container.findViewById(R.id.add_button);
        if (view != null) {
            container.removeView(view);
        }
    }


    @Override
    protected int getTitleId() {
        return R.string.morse_input;
    }


}