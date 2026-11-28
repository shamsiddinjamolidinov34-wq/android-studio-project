package uz.musiqa.piyanino;

import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SoundGenerator soundGenerator;
    private PianoView pianoView;
    private TextView tvNoteDisplay;
    private TextView tvOctave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_main);

        soundGenerator = new SoundGenerator();
        pianoView = findViewById(R.id.pianoView);
        tvNoteDisplay = findViewById(R.id.tvNoteDisplay);
        tvOctave = findViewById(R.id.tvOctave);

        Button btnOctaveDown = findViewById(R.id.btnOctaveDown);
        Button btnOctaveUp = findViewById(R.id.btnOctaveUp);
        Button btnToggleLabels = findViewById(R.id.btnToggleLabels);

        pianoView.setOnNotePlayedListener((noteName, midiNote) -> {
            tvNoteDisplay.setText("Nota: " + noteName);
            soundGenerator.playNote(midiNote);
        });

        btnOctaveDown.setOnClickListener(v -> {
            pianoView.setBaseOctave(pianoView.getBaseOctave() - 1);
            tvOctave.setText("Oktava: " + pianoView.getBaseOctave());
        });

        btnOctaveUp.setOnClickListener(v -> {
            pianoView.setBaseOctave(pianoView.getBaseOctave() + 1);
            tvOctave.setText("Oktava: " + pianoView.getBaseOctave());
        });

        btnToggleLabels.setOnClickListener(v -> {
            pianoView.toggleLabelMode();
            btnToggleLabels.setText(pianoView.isUseSolfege() ? "Do-Re-Mi" : "C-D-E");
        });
    }
}
