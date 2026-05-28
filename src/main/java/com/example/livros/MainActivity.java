package com.example.livros;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import api.GoogleBooksApi;
import api.RetrofitClient;
import models.GoogleBooksResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText edtBusca;
    private Button btnBuscar;
    private RecyclerView recyclerLivros;
    private LivroAdapter adapter;
    private List<GoogleBooksResponse.Item> listaDeLivros = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtBusca = findViewById(R.id.edtBusca);
        btnBuscar = findViewById(R.id.btnBuscar);
        recyclerLivros = findViewById(R.id.recyclerLivros);

        recyclerLivros.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LivroAdapter(listaDeLivros);
        recyclerLivros.setAdapter(adapter);

        btnBuscar.setOnClickListener(v -> {
            String termo = edtBusca.getText().toString();
            if (!termo.isEmpty()) {
                buscarLivrosNaApi(termo);
            }
        });
    }

    private void buscarLivrosNaApi(String query) {
        GoogleBooksApi api = RetrofitClient.getClient().create(GoogleBooksApi.class);
        api.buscarLivros(query).enqueue(new Callback<GoogleBooksResponse>() {
            @Override
            public void onResponse(Call<GoogleBooksResponse> call, Response<GoogleBooksResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaDeLivros.clear();
                    if (response.body().items != null) {
                        listaDeLivros.addAll(response.body().items);
                    }
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<GoogleBooksResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erro: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}