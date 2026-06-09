package com.example.livros.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Livro geolocalizado cadastrado pelo usuário e salvo no Firebase Firestore.
 * Implementa Serializable para poder ser enviado entre Activities via Intent.
 *
 * Possui construtor vazio e getters/setters porque o Firestore exige isso
 * para converter os documentos automaticamente em objetos (toObject).
 */
public class LivroSalvo implements Serializable {

    // ID do documento no Firestore (não é gravado dentro do próprio documento)
    @Exclude
    private String documentId;

    private String title;
    private String authors;
    private String publisher;
    private String publishedDate;
    private String thumbnailUrl;

    private String situation;      // Biblioteca, Livraria, Aula, Indicação...
    private String readingStatus;  // Quero ler, Lendo, Concluído
    private String note;           // Observação pessoal

    private double latitude;
    private double longitude;
    private boolean hasLocation;   // false se o usuário negou a permissão de GPS

    private long timestamp;        // momento do cadastro (para ordenar a lista)

    /** Construtor vazio obrigatório para o Firestore. */
    public LivroSalvo() { }

    public LivroSalvo(String title, String authors, String publisher, String publishedDate,
                     String thumbnailUrl, String situation, String readingStatus, String note,
                     double latitude, double longitude, boolean hasLocation, long timestamp) {
        this.title = title;
        this.authors = authors;
        this.publisher = publisher;
        this.publishedDate = publishedDate;
        this.thumbnailUrl = thumbnailUrl;
        this.situation = situation;
        this.readingStatus = readingStatus;
        this.note = note;
        this.latitude = latitude;
        this.longitude = longitude;
        this.hasLocation = hasLocation;
        this.timestamp = timestamp;
    }

    @Exclude
    public String getDocumentId() { return documentId; }

    @Exclude
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthors() { return authors; }
    public void setAuthors(String authors) { this.authors = authors; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getPublishedDate() { return publishedDate; }
    public void setPublishedDate(String publishedDate) { this.publishedDate = publishedDate; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public String getSituation() { return situation; }
    public void setSituation(String situation) { this.situation = situation; }

    public String getReadingStatus() { return readingStatus; }
    public void setReadingStatus(String readingStatus) { this.readingStatus = readingStatus; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public boolean isHasLocation() { return hasLocation; }
    public void setHasLocation(boolean hasLocation) { this.hasLocation = hasLocation; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    /** Texto formatado das coordenadas, para exibir na lista. */
    @Exclude
    public String getCoordinatesText() {
        if (!hasLocation) return "Local não informado";
        return String.format(java.util.Locale.US, "Lat: %.5f, Lon: %.5f", latitude, longitude);
    }
}
