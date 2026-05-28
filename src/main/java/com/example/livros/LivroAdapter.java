package com.example.livros;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import models.GoogleBooksResponse;
import java.util.List;

public class LivroAdapter extends RecyclerView.Adapter<LivroAdapter.LivroViewHolder> {
    private List<GoogleBooksResponse.Item> listaDeLivros;

    public LivroAdapter(List<GoogleBooksResponse.Item> listaDeLivros) {
        this.listaDeLivros = listaDeLivros;
    }

    @NonNull @Override
    public LivroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_livro, parent, false);
        return new LivroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LivroViewHolder holder, int position) {
        GoogleBooksResponse.Item item = listaDeLivros.get(position);
        if (item.volumeInfo != null) {
            holder.txtTitulo.setText(item.volumeInfo.title != null ? item.volumeInfo.title : "Sem Título");

            if (item.volumeInfo.authors != null && !item.volumeInfo.authors.isEmpty()) {
                holder.txtAutor.setText("Autor: " + String.join(", ", item.volumeInfo.authors));
            } else {
                holder.txtAutor.setText("Autor desconhecido");
            }
        }
    }

    @Override
    public int getItemCount() {
        return listaDeLivros != null ? listaDeLivros.size() : 0;
    }

    public static class LivroViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtAutor;
        public LivroViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTituloLista);
            txtAutor = itemView.findViewById(R.id.txtAutorLista);
        }
    }
}