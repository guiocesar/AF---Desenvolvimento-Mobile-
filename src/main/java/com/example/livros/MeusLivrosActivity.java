package com.example.livros;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.livros.adapter.AdaptadorLivrosSalvos;
import com.example.livros.model.LivroSalvo;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista os livros cadastrados (salvos no Firebase).
 * - clique curto: abre a tela de edição (status/observação);
 * - clique longo: pergunta se deseja excluir o livro.
 * Usa um listener em tempo real, então a lista se atualiza sozinha.
 */
public class MeusLivrosActivity extends AppCompatActivity implements AdaptadorLivrosSalvos.OnItemActionListener {

    private RecyclerView rvBooks;
    private TextView tvEmpty;
    private final List<LivroSalvo> books = new ArrayList<>();
    private AdaptadorLivrosSalvos adapter;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_meus_livros);
        setTitle("Meus Livros");

        rvBooks = findViewById(R.id.rvBooks);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdaptadorLivrosSalvos(books, this);
        rvBooks.setAdapter(adapter);

        listenForBooks();
    }

    /** Escuta a coleção "livros" no Firestore em tempo real. */
    private void listenForBooks() {
        db.collection("livros")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Erro ao carregar: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    books.clear();
                    if (snapshots != null) {
                        for (QueryDocumentSnapshot doc : snapshots) {
                            LivroSalvo book = doc.toObject(LivroSalvo.class);
                            book.setDocumentId(doc.getId());
                            books.add(book);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(books.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public void onItemClick(LivroSalvo book) {
        // Clique curto -> abre a tela de edição
        Intent intent = new Intent(this, EditarLivroActivity.class);
        intent.putExtra("book", book);
        startActivity(intent);
    }

    @Override
    public void onItemLongClick(LivroSalvo book) {
        // Clique longo -> confirma exclusão
        new AlertDialog.Builder(this)
                .setTitle("Excluir livro")
                .setMessage("Deseja excluir \"" + book.getTitle() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> deleteBook(book))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deleteBook(LivroSalvo book) {
        if (book.getDocumentId() == null) return;
        db.collection("livros").document(book.getDocumentId())
                .delete()
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Livro excluído.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao excluir: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}
