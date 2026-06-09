package com.example.livros;

import android.Manifest;
import android.content.pm.PackageManager;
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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.livros.model.LivroSalvo;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Tela de cadastro do livro geolocalizado:
 * - mostra os dados vindos da API;
 * - solicita permissão de localização em tempo de execução;
 * - captura latitude/longitude reais do aparelho (GPS);
 * - trata o caso de permissão negada;
 * - permite escolher onde/situação, status de leitura e observação;
 * - salva tudo no Firebase Firestore.
 */
public class CadastrarLivroActivity extends AppCompatActivity {

    private TextView tvTitle, tvAuthors, tvDetails, tvLocation;
    private ImageView ivCover;
    private Spinner spSituation, spStatus;
    private EditText etNote;
    private Button btnCaptureLocation, btnSave;
    private ProgressBar progressBar;

    // Dados do livro vindos da API
    private String title, authors, publisher, publishedDate, thumbnailUrl;

    // Localização capturada
    private double latitude = 0.0;
    private double longitude = 0.0;
    private boolean hasLocation = false;

    private FusedLocationProviderClient fusedLocationClient;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // Launcher para pedir a permissão de localização em tempo de execução
    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    captureLocation();
                } else {
                    // Caso em que o usuário NEGA a permissão de localização
                    handlePermissionDenied();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_cadastrar_livro);
        setTitle("Cadastrar Livro");

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tvTitle = findViewById(R.id.tvTitle);
        tvAuthors = findViewById(R.id.tvAuthors);
        tvDetails = findViewById(R.id.tvDetails);
        tvLocation = findViewById(R.id.tvLocation);
        ivCover = findViewById(R.id.ivCover);
        spSituation = findViewById(R.id.spSituation);
        spStatus = findViewById(R.id.spStatus);
        etNote = findViewById(R.id.etNote);
        btnCaptureLocation = findViewById(R.id.btnCaptureLocation);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        // Recupera os dados enviados pela tela de busca
        title = getIntent().getStringExtra("title");
        authors = getIntent().getStringExtra("authors");
        publisher = getIntent().getStringExtra("publisher");
        publishedDate = getIntent().getStringExtra("publishedDate");
        thumbnailUrl = getIntent().getStringExtra("thumbnailUrl");

        tvTitle.setText(title);
        tvAuthors.setText(authors);
        tvDetails.setText(publisher + " • " + publishedDate);
        if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
            Glide.with(this).load(thumbnailUrl).placeholder(R.drawable.ic_livro).into(ivCover);
        }

        // Preenche os spinners com os arrays definidos em strings.xml
        spSituation.setAdapter(ArrayAdapter.createFromResource(this,
                R.array.situations, android.R.layout.simple_spinner_dropdown_item));
        spStatus.setAdapter(ArrayAdapter.createFromResource(this,
                R.array.reading_status, android.R.layout.simple_spinner_dropdown_item));

        btnCaptureLocation.setOnClickListener(v -> requestLocation());
        btnSave.setOnClickListener(v -> saveBook());
    }

    /** Verifica a permissão e dispara o pedido se necessário. */
    private void requestLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            captureLocation();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    /** Captura a localização atual real do aparelho usando o GPS. */
    private void captureLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        tvLocation.setText("Obtendo localização...");
        CancellationTokenSource cts = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                        hasLocation = true;
                        tvLocation.setText(String.format(java.util.Locale.US,
                                "Lat: %.6f | Lon: %.6f", latitude, longitude));
                    } else {
                        tvLocation.setText("Não foi possível obter a localização. Tente novamente.");
                    }
                })
                .addOnFailureListener(e ->
                        tvLocation.setText("Erro ao obter localização: " + e.getMessage()));
    }

    /** Tratamento quando o usuário nega a permissão de localização. */
    private void handlePermissionDenied() {
        hasLocation = false;
        tvLocation.setText("Permissão de localização negada.");
        new AlertDialog.Builder(this)
                .setTitle("Localização necessária")
                .setMessage("O aplicativo usa o GPS para registrar onde o livro foi encontrado. "
                        + "Sem a permissão, o livro será salvo sem coordenadas. "
                        + "Você pode liberar a permissão nas configurações do aparelho.")
                .setPositiveButton("Entendi", null)
                .show();
    }

    /** Monta o objeto e grava no Firebase Firestore. */
    private void saveBook() {
        String situation = spSituation.getSelectedItem().toString();
        String status = spStatus.getSelectedItem().toString();
        String note = etNote.getText().toString().trim();

        LivroSalvo book = new LivroSalvo(
                title, authors, publisher, publishedDate, thumbnailUrl,
                situation, status, note,
                latitude, longitude, hasLocation,
                System.currentTimeMillis()
        );

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        db.collection("livros")
                .add(book)
                .addOnSuccessListener(documentReference -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Livro salvo com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Erro ao salvar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
