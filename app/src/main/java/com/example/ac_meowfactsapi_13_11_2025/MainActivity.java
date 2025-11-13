package com.example.ac_meowfactsapi_13_11_2025;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ac_meowfactsapi_13_11_2025.api.MeowApi;
import com.example.ac_meowfactsapi_13_11_2025.api.MeowResponse;
import com.example.ac_meowfactsapi_13_11_2025.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_EDIT = 100;

    private DBHelper db;
    private FactAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DBHelper(this);

        RecyclerView rv = findViewById(R.id.rvFacts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FactAdapter(new FactAdapter.Listener() {
            @Override
            public void onEdit(CatFact fact) {
                Intent i = new Intent(MainActivity.this, EditFactActivity.class);
                i.putExtra(EditFactActivity.EXTRA_ID, fact.id);
                startActivityForResult(i, REQ_EDIT);
            }

            @Override
            public void onDelete(CatFact fact) {
                boolean ok = db.deleteFact(fact.id);
                if (ok) {
                    Toast.makeText(MainActivity.this, "Eliminado", Toast.LENGTH_SHORT).show();
                    loadFacts();
                } else {
                    Toast.makeText(MainActivity.this, "No se pudo eliminar", Toast.LENGTH_SHORT).show();
                }
            }
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btnAddManual).setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, EditFactActivity.class);
            startActivityForResult(i, REQ_EDIT);
        });

        findViewById(R.id.btnFetchApi).setOnClickListener(v -> fetchFromApi());

        loadFacts();
    }

    private void loadFacts() {
        adapter.setItems(db.getAllFacts());
    }

    private void fetchFromApi() {
        MeowApi api = RetrofitClient.getInstance().create(MeowApi.class);
        // Obtener aleatorio en español
        api.getRandomFact("esp").enqueue(new Callback<MeowResponse>() {
            @Override
            public void onResponse(Call<MeowResponse> call, Response<MeowResponse> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().data == null || response.body().data.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Respuesta inválida", Toast.LENGTH_SHORT).show();
                    return;
                }
                String fact = response.body().data.get(0);
                long id = db.insertFact(fact);
                if (id != -1) {
                    Toast.makeText(MainActivity.this, "Dato guardado", Toast.LENGTH_SHORT).show();
                    loadFacts();
                } else {
                    Toast.makeText(MainActivity.this, "Error al guardar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MeowResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_EDIT && resultCode == RESULT_OK) {
            loadFacts();
        }
    }
}