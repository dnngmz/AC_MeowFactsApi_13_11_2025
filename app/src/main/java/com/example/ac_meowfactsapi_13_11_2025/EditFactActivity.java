package com.example.ac_meowfactsapi_13_11_2025;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EditFactActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "extra_id";

    private EditText edtFact;
    private DBHelper db;
    private Integer factId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_fact);

        edtFact = findViewById(R.id.edtFact);
        findViewById(R.id.btnSave).setOnClickListener(v -> onSave());
        db = new DBHelper(this);

        if (getIntent() != null && getIntent().hasExtra(EXTRA_ID)) {
            factId = getIntent().getIntExtra(EXTRA_ID, -1);
            if (factId != -1) {
                CatFact f = db.getFactById(factId);
                if (f != null) edtFact.setText(f.fact);
            }
        }
    }

    private void onSave() {
        String text = edtFact.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Ingrese un texto", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean ok;
        if (factId == null || factId == -1) {
            ok = db.insertFact(text) != -1;
        } else {
            ok = db.updateFact(factId, text);
        }
        if (ok) {
            Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}
