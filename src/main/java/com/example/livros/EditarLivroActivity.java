package com.example.livros;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.livros.model.LivroSalvo;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Tela de visualização/edição de um livro já cadastrado.
 * Permite alterar o status de leitura e a observação pessoal,
 * atualizando o documento no Firebase Firestore.
 */
public class EditarLivroActivity extends AppCompatActivity {

    private TextView tvTitle, tvAuthors, tvDetails, tvLocation, tvSituation;
    private ImageView ivCover;
    private Spinner spStatus;
    private EditText etNote;
    private Button btnUpdate;
    private ProgressBar progressBar;

    private LivroSalvo book;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_editar_livro);
        setTitle("Editar Livro");

        tvTitle = findViewById(R.id.tvTitle);
        tvAuthors = findViewById(R.id.tvAuthors);
        tvDetails = findViewById(R.id.tvDetails);
        tvLocation = findViewById(R.id.tvLocation);
        tvSituation = findViewById(R.id.tvSituation);
        ivCover = findViewById(R.id.ivCover);
        spStatus = findViewById(R.id.spStatus);
        etNote = findViewById(R.id.etNote);
        btnUpdate = findViewById(R.id.btnUpdate);
        progressBar = findViewById(R.id.progressBar);

        book = (LivroSalvo) getIntent().getSerializableExtra("book");
        if (book == null) {
            Toast.makeText(this, "Livro inválido.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText(book.getTitle());
        tvAuthors.setText(book.getAuthors());
        tvDetails.setText(book.getPublisher() + " • " + book.getPublishedDate());
        tvSituation.setText("Onde/situação: " + book.getSituation());
        tvLocation.setText(book.getCoordinatesText());

        if (book.getThumbnailUrl() != null && !book.getThumbnailUrl().isEmpty()) {
            Glide.with(this).load(book.getThumbnailUrl()).placeholder(R.drawable.ic_livro).into(ivCover);
        }

        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.reading_status, android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);
        // Seleciona o status atual no spinner
        int pos = statusAdapter.getPosition(book.getReadingStatus());
        if (pos >= 0) spStatus.setSelection(pos);

        etNote.setText(book.getNote());

        btnUpdate.setOnClickListener(v -> updateBook());
    }

    private void updateBook() {
        if (book.getDocumentId() == null) return;

        String newStatus = spStatus.getSelectedItem().toString();
        String newNote = etNote.getText().toString().trim();

        progressBar.setVisibility(View.VISIBLE);
        btnUpdate.setEnabled(false);

        Map<String, Object> updates = new HashMap<>();
        updates.put("readingStatus", newStatus);
        updates.put("note", newNote);

        db.collection("livros").document(book.getDocumentId())
                .update(updates)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Livro atualizado!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnUpdate.setEnabled(true);
                    Toast.makeText(this, "Erro ao atualizar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
