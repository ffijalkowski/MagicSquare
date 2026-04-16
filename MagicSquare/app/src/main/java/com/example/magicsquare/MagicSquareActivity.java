package com.example.magicsquare;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.GridLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MagicSquareActivity extends AppCompatActivity {

    EditText[][] cells = new EditText[3][3];
    int[][] solution = new int[3][3];
    int magicSum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_magic_square);

        GridLayout grid = findViewById(R.id.grid);
        TextView message = findViewById(R.id.message);

        int level = getIntent().getIntExtra("LEVEL", 3);

        generateMagicSquare();

        // create grid 4x4 (3x3 + sums)
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {

                EditText cell = new EditText(this);
                cell.setEms(2);

                if (j == 3 && i < 3) {
                    int sum = solution[i][0] + solution[i][1] + solution[i][2];
                    cell.setText(String.valueOf(sum));
                    cell.setEnabled(false);
                }

                else if (i == 3 && j < 3) {
                    int sum = solution[0][j] + solution[1][j] + solution[2][j];
                    cell.setText(String.valueOf(sum));
                    cell.setEnabled(false);
                }

                else if (i == 3 && j == 3) {
                    cell.setBackground(null);
                    cell.setEnabled(false);
                    cell.setText("");
                }

                else {
                    cell.setText(String.valueOf(solution[i][j]));
                    cells[i][j] = cell;
                }

                grid.addView(cell);
            }
        }

        hideCells(level);

        findViewById(R.id.rulesBtn).setOnClickListener(v -> {
            Intent browserIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://en.wikipedia.org/wiki/Magic_square")
            );
            startActivity(browserIntent);
        });

        findViewById(R.id.checkBtn).setOnClickListener(v -> {
            message.setText(checkSolution());
        });

        findViewById(R.id.exitBtn).setOnClickListener(v -> {
            Intent result = new Intent();
            boolean success = checkSolution().equals("Correct!");
            result.putExtra("RESULT", success);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    private void generateMagicSquare() {
        int[][] base = {
                {8,1,6},
                {3,5,7},
                {4,9,2}
        };

        solution = base;

        // apply random transformations
        int rotations = (int)(Math.random() * 4);
        for (int r = 0; r < rotations; r++) {
            solution = rotate(solution);
        }

        if (Math.random() > 0.5) {
            solution = reflect(solution);
        }

        magicSum = solution[0][0] + solution[0][1] + solution[0][2];
    }

    private int[][] rotate(int[][] m) {
        int[][] r = new int[3][3];
        for (int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                r[j][2-i] = m[i][j];
        return r;
    }

    private int[][] reflect(int[][] m) {
        int[][] r = new int[3][3];
        for (int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                r[i][2-j] = m[i][j];
        return r;
    }

    private void hideCells(int level) {
        List<int[]> positions = new ArrayList<>();

        for (int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                positions.add(new int[]{i,j});

        Collections.shuffle(positions);

        for (int k = 0; k < level && k < positions.size(); k++) {
            int i = positions.get(k)[0];
            int j = positions.get(k)[1];

            cells[i][j].setText("");
            cells[i][j].setEnabled(true);
        }


        for (int k = level; k < positions.size(); k++) {
            int i = positions.get(k)[0];
            int j = positions.get(k)[1];

            cells[i][j].setEnabled(false);
        }
    }

    private boolean hasMissingDigits() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String text = cells[i][j].getText().toString().trim();
                if (text.isEmpty()) return true;
            }
        }
        return false;
    }

    private boolean hasNumberGreaterThanNine() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int val = Integer.parseInt(cells[i][j].getText().toString());
                if (val > 9) return true;
            }
        }
        return false;
    }

    private boolean hasDuplicates() {
        Set<Integer> seen = new HashSet<>();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int val = Integer.parseInt(cells[i][j].getText().toString());

                if (seen.contains(val)) return true;
                seen.add(val);
            }
        }
        return false;
    }

    private boolean hasZero() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int val = Integer.parseInt(cells[i][j].getText().toString());
                if (val == 0) return true;
            }
        }
        return false;
    }

    private String checkSolution() {
        try {

            if (hasMissingDigits()) return "Fill all fields";
            if (hasZero()) return "No zeros allowed";
            if (hasDuplicates()) return "Numbers must not repeat";
            if (hasNumberGreaterThanNine()) return "Use numbers 1–9 only";

            int[][] input = new int[3][3];

            for (int i=0;i<3;i++)
                for(int j=0;j<3;j++)
                    input[i][j] = Integer.parseInt(cells[i][j].getText().toString());

            // check rows
            for (int i=0;i<3;i++) {
                int sum=0;
                for(int j=0;j<3;j++) sum+=input[i][j];
                if(sum!=magicSum) return "Row sums are incorrect";
            }

            // check columns
            for (int j=0;j<3;j++) {
                int sum=0;
                for(int i=0;i<3;i++) sum+=input[i][j];
                if(sum!=magicSum) return "Column sums are incorrect";
            }
            return "Correct!";

        } catch(Exception e){
            return "Invalid input";
        }
    }
}
