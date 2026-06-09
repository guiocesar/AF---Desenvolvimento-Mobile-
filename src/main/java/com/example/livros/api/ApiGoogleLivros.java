package com.example.livros.api;

import com.example.livros.model.RespostaLivros;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Endpoints da API pública do Google Books.
 * Documentação: https://developers.google.com/books/docs/v1/reference/volumes/list
 */
public interface ApiGoogleLivros {

    // GET https://www.googleapis.com/books/v1/volumes?q=...&maxResults=...
    @GET("volumes")
    Call<RespostaLivros> searchBooks(
            @Query("q") String query,
            @Query("maxResults") int maxResults
    );
}
