package com.example.livros.model;

import java.util.List;

/**
 * Informações da obra retornadas pela API do Google Books.
 */
public class InfoLivro {
    public String title;
    public List<String> authors;
    public String publisher;
    public String publishedDate;
    public LinksImagem imageLinks;

    /** Junta a lista de autores em uma única String legível. */
    public String getAuthorsText() {
        if (authors == null || authors.isEmpty()) {
            return "Autor desconhecido";
        }
        return String.join(", ", authors);
    }

    public String getPublisherText() {
        return (publisher == null || publisher.isEmpty()) ? "Editora não informada" : publisher;
    }

    public String getPublishedDateText() {
        return (publishedDate == null || publishedDate.isEmpty()) ? "Data não informada" : publishedDate;
    }

    public String getThumbnailUrl() {
        if (imageLinks == null) return null;
        String url = imageLinks.thumbnail != null ? imageLinks.thumbnail : imageLinks.smallThumbnail;
        // A API costuma devolver http; trocamos por https para carregar no Android.
        if (url != null) url = url.replace("http://", "https://");
        return url;
    }
}
