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

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import com.paddlesandbugs.dahdidahdit.MorseCode;
import com.paddlesandbugs.dahdidahdit.R;
import com.paddlesandbugs.dahdidahdit.base.AbstractTrainerActivity;
import com.paddlesandbugs.dahdidahdit.base.DefaultLearningStrategy;
import com.paddlesandbugs.dahdidahdit.base.LearningStrategy;
import com.paddlesandbugs.dahdidahdit.base.MainActivity;
import com.paddlesandbugs.dahdidahdit.params.GeneralParameters;
import com.paddlesandbugs.dahdidahdit.settings.SettingsActivity;

public class CopyTrainerActivity extends AbstractTrainerActivity {


    private static final String LOG_TAG = CopyTrainerActivity.class.getSimpleName();


    public static void callMe(Context context) {
        if (!CopyTrainerIntro.callMe(context)) {
            Intent intent = new Intent(context, CopyTrainerActivity.class);
            context.startActivity(intent);
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        if (prefs.getBoolean("copytrainer_show_stats", false)) {
            showStats(R.id.textCopyTrainerSubtitle);
        }
    }


    private void showStats(int id) {
        TextView v2 = findViewById(id);
        if (v2 != null) {
            final LearningStrategy strat = getLearningStrategy();
            if (strat instanceof DefaultLearningStrategy) {
                DefaultLearningStrategy defStrat = (DefaultLearningStrategy) strat;
                // If you see this string, you need at least 1 session to advance.
                final int neededSessions = Math.max(1, defStrat.getNumOfGoodSessionsUntilNextLevel());
                final String str1 = getResources().getQuantityString(R.plurals.copytrainer_num_good_sessions_needed, neededSessions, neededSessions);
                GeneralParameters p = createParams();
                int wpm = p.current().getWpm();
                int effWpm = p.current().getEffWPM();
                int kochLevel = p.current().getKochLevel() + 1;
                final String str2 = getResources().getString(R.string.copytrainer_morse_stats, wpm, effWpm, kochLevel);
                v2.setText(str1 + "\n" + str2);
                v2.setVisibility(View.VISIBLE);
            }
        }
    }


    @Override
    protected void onCreateCallback() {
        MainActivity.setActivity(this, MainActivity.COPYTRAINER);
        MainActivity.getCopyTrainer(this).rerouteLearning(this, getClass());
    }


    protected int getMenuID() {
        return R.menu.menu_copytrainer;
    }


    @Override
    protected String getHelpPageName() {
        return getString(R.string.helpurl_copytraining);
    }


    @Override
    protected String getSettingsPart() {
        return SettingsActivity.SETTINGS_PART_COPYTRAINER;
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_relearn_char: {
                relearnLastChar();
                return true;
            }
            case R.id.action_show_graffiti_cheatsheet: {
                GraffitiCheatSheetActivity.callMe(this);
            }
            default: {
                return super.onOptionsItemSelected(item);
            }
        }
    }


    private void relearnLastChar() {
        GeneralParameters p = createParams();
        int kochLevel = p.current().getKochLevel();
        MorseCode.CharacterList chars = MainActivity.getCopyTrainer(this).getSequence().getChar(kochLevel);
        LearnNewCharActivity.callMe(this, chars);

        finish();
    }


    @Override
    protected GeneralParameters createParams() {
        CopyTrainerParams p = new CopyTrainerParams(this);
        p.update(this);
        return p;
    }


    @Override
    protected LearningStrategy getLearningStrategy() {
        return MainActivity.getCopyTrainer(this).get();
    }


    @Override
    protected int createTitleID() {
        return R.string.copytrainer_title;
    }


    @Override
    protected void callGrading(String text, Object misc, Activity a) {
        GradingActivity.callMe(a, text);
    }

}