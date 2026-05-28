package api;

import com.example.livros.models.GoogleBooksResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GoogleBooksApi {
    @GET("volumes")
    Call<GoogleBooksResponse> buscarLivros(@Query("q") String query);
}