package com.louisagareiss;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final int MIN_DIFFICULTY = 1;
    private static final int MAX_DIFFICULTY = 7;
    /** Stufe 1 leert 9 Felder, jede weitere Stufe ein Feld mehr (Stufe 7 = 15 Felder). */
    private static final int EMPTY_FIELDS_OFFSET = 8;

    private static final String STATE_BOARD = "board";
    private static final String STATE_FIXED = "fixed";
    private static final String STATE_DIFFICULTY = "difficulty";

    private static final int COLOR_FIXED = Color.GRAY;
    private static final int COLOR_ENTERED = Color.BLACK;

    private final int[][] buttonIDs =
            {{R.id.button1, R.id.button2, R.id.button5, R.id.button6},
             {R.id.button3, R.id.button4, R.id.button7, R.id.button8},
             {R.id.button9, R.id.button10, R.id.button13, R.id.button14},
             {R.id.button11, R.id.button12, R.id.button15, R.id.button16}};

    private Sodoku4x4 sodoku;
    /** Merkt sich, welche Felder vorbelegt sind (fuer die Wiederherstellung nach Drehen). */
    private boolean[] fixed = new boolean[16];
    private int difficulty = MIN_DIFFICULTY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        applySystemBarInsets(toolbar);

        sodoku = new Sodoku4x4();
        if (savedInstanceState != null) {
            difficulty = savedInstanceState.getInt(STATE_DIFFICULTY, MIN_DIFFICULTY);
            sodoku.fromArray(savedInstanceState.getIntArray(STATE_BOARD));
            fixed = savedInstanceState.getBooleanArray(STATE_FIXED);
            fillButtons();
        } else {
            newGame();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putIntArray(STATE_BOARD, sodoku.toArray());
        outState.putBooleanArray(STATE_FIXED, fixed);
        outState.putInt(STATE_DIFFICULTY, difficulty);
    }

    /** Toolbar unter die Statusleiste und Spielfeld ueber die Navigationsleiste schieben. */
    private void applySystemBarInsets(Toolbar toolbar) {
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            toolbar.setPadding(bars.left, bars.top, bars.right, 0);
            v.setPadding(0, 0, 0, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void newGame() {
        sodoku = new Sodoku4x4();
        sodoku.clearRandomFields(difficulty + EMPTY_FIELDS_OFFSET);
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                fixed[row * 4 + col] = sodoku.getValue(row, col) != 0;
            }
        }
        fillButtons();
    }

    private void fillButtons() {
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                Button button = findViewById(buttonIDs[row][col]);
                button.setTag(R.id.tag_row, row);
                button.setTag(R.id.tag_col, col);
                boolean isFixed = fixed[row * 4 + col];
                // setOnClickListener macht den Button klickbar, daher setClickable danach
                button.setOnClickListener(isFixed ? null : this::onFieldClick);
                button.setClickable(!isFixed);
                button.setTextColor(isFixed ? COLOR_FIXED : COLOR_ENTERED);
                updateButtonText(button, sodoku.getValue(row, col));
            }
        }
    }

    private void updateButtonText(Button button, int value) {
        button.setText(value == 0 ? getString(R.string.empty_field) : String.valueOf(value));
    }

    private void onFieldClick(View view) {
        int row = (int) view.getTag(R.id.tag_row);
        int col = (int) view.getTag(R.id.tag_col);
        String[] choices = {"1", "2", "3", "4", getString(R.string.clear_field)};

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.field_dialog_title, row + 1, col + 1))
                .setItems(choices, (dialog, which) -> onValueChosen((Button) view, row, col, which))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** @param which Index in der Auswahlliste: 0-3 entsprechen den Werten 1-4, 4 = Feld leeren */
    private void onValueChosen(Button button, int row, int col, int which) {
        if (which == 4) {
            sodoku.clearValue(row, col);
            updateButtonText(button, 0);
            return;
        }
        int value = which + 1;
        if (!sodoku.trySetValue(row, col, value)) {
            Toast.makeText(this, getString(R.string.value_not_allowed, value), Toast.LENGTH_SHORT).show();
            return;
        }
        updateButtonText(button, value);
        if (sodoku.solved()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.won_title)
                    .setMessage(R.string.won_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_new_game) {
            newGame();
            return true;
        } else if (id == R.id.action_settings) {
            showDifficultyDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDifficultyDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_difficulty, null);
        final NumberPicker picker = dialogView.findViewById(R.id.numberpicker);
        picker.setMinValue(MIN_DIFFICULTY);
        picker.setMaxValue(MAX_DIFFICULTY);
        picker.setValue(difficulty);

        new AlertDialog.Builder(this)
                .setTitle(R.string.difficulty_title)
                .setView(dialogView)
                .setPositiveButton(R.string.ok, (dialog, which) -> difficulty = picker.getValue())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
