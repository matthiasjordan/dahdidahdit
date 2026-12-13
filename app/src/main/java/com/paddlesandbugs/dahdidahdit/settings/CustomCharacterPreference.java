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
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceViewHolder;

import com.paddlesandbugs.dahdidahdit.MorseCode;
import com.paddlesandbugs.dahdidahdit.R;
import com.paddlesandbugs.dahdidahdit.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Preference widget that saves custom characters for use in Morse code.
 */
public class CustomCharacterPreference extends Preference {

    private static final String RECORD_SEP = "\n";
    private static final String FIELD_SEP = "\r";

    private LinearLayout list;


    public CustomCharacterPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }


    public CustomCharacterPreference(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setShouldDisableView(false);
        setLayoutResource(R.layout.customcharacter_preference);
    }


    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        list = (LinearLayout) holder.findViewById(R.id.list);

        List<CustomCharacterDTO> values = getPersistedList();
        for (CustomCharacterDTO value : values) {
            addRow(value);
        }
    }


    public static List<CustomCharacterDTO> getList(Context context, String prefsKey) {
        String str = PreferenceManager.getDefaultSharedPreferences(context).getString(prefsKey, "");
        return persistedStringToList(str);
    }


    private List<CustomCharacterDTO> getPersistedList() {
        final String fullStr = getPersistedString("");
        return persistedStringToList(fullStr);
    }


    private void persistList(List<CustomCharacterDTO> items) {
        final String str = listToPersistedString(items);
        persistString(str);
    }


    public void persistList(SharedPreferences prefs, List<CustomCharacterDTO> items) {
        final String str = listToPersistedString(items);
        final String key = getContext().getResources().getString(R.string.custom_letters_key);
        prefs.edit().putString(key, str).apply();
    }


    @Override
    public void onDetached() {
        super.onDetached();
        Log.i("CCP", "detached");
        List<CustomCharacterDTO> list = new ArrayList<>();
        for (int i = 0; (i < this.list.getChildCount()); i++) {
            View v = this.list.getChildAt(i);
            if (v instanceof CustomCharacter) {
                CustomCharacter cc = (CustomCharacter) v;
                final CustomCharacterDTO dto = cc.toDTO();
                if (dto != null) {
                    list.add(dto);
                }
            }
        }
        persistList(list);
        notifyChanged();
    }


    public void addEmptyRow() {
        if ((list == null)) {
            return;
        }

        final CustomCharacter child = createCustomCharacter();
        list.addView(child);
    }


    private void addRow(CustomCharacterDTO dto) {
        if (list == null) {
            return;
        }

        if (dto != null) {
            final CustomCharacter child = createCustomCharacter();
            child.setCharacter(dto.character);
            child.setMorseCode(dto.morseCode);
            list.addView(child);
        }
    }


    @NonNull
    private CustomCharacter createCustomCharacter() {
        final CustomCharacter child = new CustomCharacter(getContext());
        child.setDeleteListener(new Runnable() {
            @Override
            public void run() {
                list.removeView(child);
            }
        });
        return child;
    }


    static class CustomCharacter extends LinearLayout {

        private static final Set<Character> MORSE_ALLOWED = Set.of('.', '-');
        private final AtomicBoolean isOkay = new AtomicBoolean(true);


        public CustomCharacter(Context context) {
            super(context);
            inflate(context, R.layout.customcharacter, this);

            final EditText characterField = findViewById(R.id.customcharacter);
            characterField.setFilters(new InputFilter[]{new AllowedCharsFilter()});
            characterField.addTextChangedListener(new TextWatcher() {
                @Override
                public void afterTextChanged(Editable s) {
                    if (!checkCharacter(s.toString())) {
                        final int color = getResources().getColor(R.color.theme_error_BackgroundColor);
                        setBackgroundColor(color);
                        isOkay.set(false);
                    } else {
                        setBackground(null);
                        isOkay.set(true);
                    }
                }


                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }


                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }
            });

            final EditText morsecodeField = findViewById(R.id.customcharactermorsecode);
            morsecodeField.setFilters(new InputFilter[]{new CharsFilter(c -> MORSE_ALLOWED.contains(c))});
        }


        private boolean checkCharacter(String s) {
            final MorseCode.CharacterData c = MorseCode.getInstance().get(s);
            if ((c != null) && !c.is(MorseCode.ADDITIONAL)) {
                // Letter already present, but not an additional one.
                return false;
            }

            if (s.startsWith("<") && !s.endsWith(">") && (s.length() == 2)) {
                // User entered something like "<a", which is nonsense
                return false;
            }

            return true;
        }


        private CustomCharacterDTO toDTO() {
            if (!isOkay.get()) {
                return null;
            }

            String character = getCharacter();
            if (character.startsWith("<") && !character.endsWith(">")) {
                // User started multi-char item like "<aa" but just didn't finish.
                character = character + ">";
            }
            final String morseCode = getMorseCode();
            CustomCharacterDTO dto = new CustomCharacterDTO(character, morseCode);
            return dto;
        }


        private void setDeleteListener(Runnable listener) {
            ImageButton deleteButton = findViewById(R.id.buttonDelete);
            deleteButton.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.run();
                }
            });
        }


        private String getCharacter() {
            final EditText view = findViewById(R.id.customcharacter);
            return view.getText().toString();
        }


        private void setCharacter(String str) {
            final EditText view = findViewById(R.id.customcharacter);
            view.setText(str);
        }


        private String getMorseCode() {
            final EditText view = findViewById(R.id.customcharactermorsecode);
            return view.getText().toString();
        }


        private void setMorseCode(String str) {
            final EditText view = findViewById(R.id.customcharactermorsecode);
            view.setText(str);
        }


        /**
         * Make sure only characters are allowed that yield true for the given function.
         */
        static class CharsFilter implements InputFilter {

            private final Function<Character, Boolean> fun;


            private CharsFilter(Function<Character, Boolean> filterFunction) {
                this.fun = filterFunction;
            }


            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                final StringBuilder builder = new StringBuilder();
                for (int i = start; i < end; i++) {
                    char c = source.charAt(i);
                    if (fun.apply(c)) {
                        builder.append(c);
                    }
                }

                boolean allCharactersValid = (builder.length() == end - start);
                return allCharactersValid ? null : builder.toString();
            }
        }


        static class AllowedCharsFilter implements InputFilter {

            /**
             * What a valid input looks like.
             * <p>
             * The subpattern <code>[\S&&[^<>]]</code> is "any character except for < and >".
             * <p>
             * The idea is that you can either enter one character or start a multi-char string
             * with "<" but when you use "<", you must enter multiple characters before the ">"
             */
            static final Pattern pattern = Pattern.compile(//
                    "(^<$)" + // A starting <
                            "|(^<[\\S&&[^<>]]+$)" + // A starting <, some characters, no >
                            "|(^<[\\S&&[^<>]]{2,}>$)" + // A starting <, some characters, a >
                            "|(^[\\S&&[^<>]]?$)" // Just one character.
            );


            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                return filter_inner(source, start, end, dest, dstart, dend);
            }


            static CharSequence filter_inner(CharSequence source, int start, int end, CharSequence dest, int dstart, int dend) {
                final StringBuilder dbuilder = new StringBuilder();
                dbuilder.append(dest.subSequence(0, dstart));
                dbuilder.append(source.subSequence(start, end));
                dbuilder.append(dest.subSequence(dend, dest.length()));
                String ddd = dbuilder.toString();

                boolean allCharactersValid = pattern.matcher(ddd).matches();
                return allCharactersValid ? null : dest.subSequence(dstart, dend);
            }
        }
    }


    /********************************************************************
     * The testable stuff
     */

    public static class CustomCharacterDTO {
        public final String character;
        public final String morseCode;


        public CustomCharacterDTO(String character, String morseCode) {
            this.character = character;
            this.morseCode = morseCode;
        }


        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            CustomCharacterDTO that = (CustomCharacterDTO) o;
            return Objects.equals(character, that.character) && Objects.equals(morseCode, that.morseCode);
        }


        @Override
        public int hashCode() {
            return Objects.hash(character, morseCode);
        }
    }


    static List<CustomCharacterDTO> persistedStringToList(String fullStr) {
        if (Utils.isBlank(fullStr)) {
            return Collections.emptyList();
        }

        String[] items = fullStr.split(Pattern.quote(RECORD_SEP));

        ArrayList<CustomCharacterDTO> res = new ArrayList<>();
        for (String item : items) {
            CustomCharacterDTO dto = fromString(item);
            if (dto != null) {
                res.add(dto);
            }
        }
        return res;
    }


    static CustomCharacterDTO fromString(String value) {
        if (Utils.isBlank(value)) {
            return null;
        }

        String[] parts = value.split(Pattern.quote(FIELD_SEP));
        if (parts.length != 2) {
            return null;
        }

        if (Utils.isBlank(parts[0]) || Utils.isBlank(parts[1])) {
            return null;
        }

        final String character = parts[0];
        final String morseCode = parts[1];
        return new CustomCharacterDTO(character, morseCode);
    }


    static String listToPersistedString(List<CustomCharacterDTO> items) {
        if ((items == null) || items.isEmpty()) {
            return "";
        }
        StringBuilder s = new StringBuilder();
        for (CustomCharacterDTO item : items) {
            final String ss = toString(item.character, item.morseCode);
            if (ss != null) {
                if (s.length() != 0) {
                    s.append(RECORD_SEP);
                }
                s.append(ss);
            }
        }
        return s.toString();
    }


    static String toString(String character, String morseCode) {
        if (Utils.isBlank(character) || Utils.isBlank(morseCode)) {
            return null;
        }
        return character + FIELD_SEP + morseCode;
    }


}
