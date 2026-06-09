package com.example.livros;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.livros.adapter.AdaptadorPesquisa;
import com.example.livros.api.ClienteApi;
import com.example.livros.model.RespostaLivros;
import com.example.livros.model.ItemLivro;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Tela inicial: pesquisa livros na API pública (Google Books) por título,
 * autor ou palavra-chave e exibe os resultados.
 */
public class PesquisaLivrosActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnSearch, btnMyBooks;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private RecyclerView rvResults;

    private final List<ItemLivro> results = new ArrayList<>();
    private AdaptadorPesquisa adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_pesquisa);
        setTitle("Buscar Livros");

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnMyBooks = findViewById(R.id.btnMyBooks);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvResults = findViewById(R.id.rvResults);

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdaptadorPesquisa(results, this::onBookSelected);
        rvResults.setAdapter(adapter);

        btnSearch.setOnClickListener(v -> searchBooks());
        btnMyBooks.setOnClickListener(v ->
                startActivity(new Intent(this, MeusLivrosActivity.class)));
    }

    /** Faz a requisição à API pública e atualiza a lista. */
    private void searchBooks() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Digite um título, autor ou palavra-chave", Toast.LENGTH_SHORT).show();
            return;
        }
        hideKeyboard();
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        ClienteApi.getApi().searchBooks(query, 20).enqueue(new Callback<RespostaLivros>() {
            @Override
            public void onResponse(@NonNull Call<RespostaLivros> call,
                                   @NonNull Response<RespostaLivros> response) {
                progressBar.setVisibility(View.GONE);
                results.clear();
                if (response.isSuccessful() && response.body() != null
                        && response.body().items != null) {
                    results.addAll(response.body().items);
                }
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
                if (results.isEmpty()) {
                    tvEmpty.setText("Nenhum livro encontrado.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<RespostaLivros> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PesquisaLivrosActivity.this,
                        "Erro ao consultar a API: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Ao tocar em um resultado, abre a tela de cadastro com os dados do livro. */
    private void onBookSelected(ItemLivro volume) {
        if (volume.volumeInfo == null) return;
        Intent intent = new Intent(this, CadastrarLivroActivity.class);
        intent.putExtra("title", volume.volumeInfo.title);
        intent.putExtra("authors", volume.volumeInfo.getAuthorsText());
        intent.putExtra("publisher", volume.volumeInfo.getPublisherText());
        intent.putExtra("publishedDate", volume.volumeInfo.getPublishedDateText());
        intent.putExtra("thumbnailUrl", volume.volumeInfo.getThumbnailUrl());
        startActivity(intent);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
