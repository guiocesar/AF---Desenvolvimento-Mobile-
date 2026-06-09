package com.example.livros.model;

import java.util.List;

/**
 * Resposta completa da busca na API do Google Books.
 */
public class RespostaLivros {
    public int totalItems;
    public List<ItemLivro> items;
}
