package models;

public class LivroGeolocalizado {
    private String titulo;
    private String autor;
    private double latitude;
    private double longitude;
    private String statusLeitura;
    private String observacao;

    public LivroGeolocalizado() {} // Obrigatório para o Firebase

    public LivroGeolocalizado(String titulo, String autor, double latitude, double longitude, String statusLeitura, String observacao) {
        this.titulo = titulo;
        this.autor = autor;
        this.latitude = latitude;
        this.longitude = longitude;
        this.statusLeitura = statusLeitura;
        this.observacao = observacao;
    }

    // Gerar Getters e Setters para todos os campos (Alt + Insert -> Getter and Setter)
}