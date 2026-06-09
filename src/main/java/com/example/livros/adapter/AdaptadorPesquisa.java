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
import com.example.livros.model.ItemLivro;

import java.util.List;

/**
 * Adapter que exibe os livros retornados pela API pública na tela de busca.
 */
public class AdaptadorPesquisa extends RecyclerView.Adapter<AdaptadorPesquisa.ViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(ItemLivro volume);
    }

    private final List<ItemLivro> books;
    private final OnBookClickListener listener;

    public AdaptadorPesquisa(List<ItemLivro> books, OnBookClickListener listener) {
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pesquisa, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemLivro volume = books.get(position);
        if (volume.volumeInfo == null) return;

        holder.tvTitle.setText(volume.volumeInfo.title);
        holder.tvAuthors.setText(volume.volumeInfo.getAuthorsText());
        holder.tvDetails.setText(
                volume.volumeInfo.getPublisherText() + " • " + volume.volumeInfo.getPublishedDateText()
        );

        String url = volume.volumeInfo.getThumbnailUrl();
        if (url != null) {
            Glide.with(holder.itemView.getContext())
                    .load(url)
                    .placeholder(R.drawable.ic_livro)
                    .into(holder.ivCover);
        } else {
            holder.ivCover.setImageResource(R.drawable.ic_livro);
        }

        holder.itemView.setOnClickListener(v -> listener.onBookClick(volume));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthors, tvDetails;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthors = itemView.findViewById(R.id.tvAuthors);
            tvDetails = itemView.findViewById(R.id.tvDetails);
        }
    }
}
