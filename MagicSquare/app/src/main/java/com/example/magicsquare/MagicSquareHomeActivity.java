package com.example.magicsquare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MagicSquareHomeActivity extends AppCompatActivity {

    TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_magic_home);

        EditText levelInput = findViewById(R.id.levelInput);
        Button playBtn = findViewById(R.id.playBtn);
        resultText = findViewById(R.id.resultText);

        playBtn.setOnClickListener(v -> {
            int level = Integer.parseInt(levelInput.getText().toString());
            Intent intent = new Intent(this, MagicSquareActivity.class);
            intent.putExtra("LEVEL", level);
            startActivityForResult(intent, 1);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (data != null) {
            boolean success = data.getBooleanExtra("RESULT", false);
            resultText.setText("Last result: " + (success ? "Success" : "Failure"));
        }
    }
}
