package com.example.livros.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.livros.R;
import com.example.livros.model.LivroSalvo;

import java.util.List;

/**
 * Adapter da listagem de livros cadastrados (salvos no Firebase).
 * Trata clique curto (editar) e clique longo (excluir).
 */
public class AdaptadorLivrosSalvos extends RecyclerView.Adapter<AdaptadorLivrosSalvos.ViewHolder> {

    public interface OnItemActionListener {
        void onItemClick(LivroSalvo book);       // clique curto -> editar
        void onItemLongClick(LivroSalvo book);    // clique longo -> excluir
    }

    private final List<LivroSalvo> books;
    private final OnItemActionListener listener;

    public AdaptadorLivrosSalvos(List<LivroSalvo> books, OnItemActionListener listener) {
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_livro_salvo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LivroSalvo book = books.get(position);

        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthors.setText(book.getAuthors());
        holder.tvStatus.setText("Status: " + book.getReadingStatus());
        holder.tvSituation.setText("Onde/situação: " + book.getSituation());
        holder.tvCoordinates.setText(book.getCoordinatesText());

        String url = book.getThumbnailUrl();
        if (url != null && !url.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(url)
                    .placeholder(R.drawable.ic_livro)
                    .into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.ic_livro);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(book));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(book);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthors, tvStatus, tvSituation, tvCoordinates;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthors = itemView.findViewById(R.id.tvAuthors);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSituation = itemView.findViewById(R.id.tvSituation);
            tvCoordinates = itemView.findViewById(R.id.tvCoordinates);
        }
    }
}
