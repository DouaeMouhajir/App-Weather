package ma.ensaf.appweather;



import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private AutoCompleteTextView searchLocation;
    private TextView cityName, temperature, weatherDescription, feelsLike;
    private TextView detailedDescription;
    private ImageView clearBtn, weatherIcon;
    private ProgressBar loadingSpinner;

    private String[] moroccanCities = {
            "Fès", "Rabat", "Casablanca", "Marrakech", "Agadir",
            "Tanger", "Tétouan", "Meknès", "Salé", "Kénitra",
            "Safi", "Essaouira", "Ouarzazate", "Ifrane", "Chefchaouen"
    };

    // Données météo en dur pour chaque ville
    private Map<String, WeatherData> weatherDataMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeWeatherData();
        initializeViews();
        setupAutoComplete();
        setupSearchListeners();
    }

    private void initializeWeatherData() {
        // Format: Ville, Température, Ressenti, Description, Détail
        weatherDataMap.put("Fès", new WeatherData("Fès, MA", 17, 15, "Ensoleillé",
                "Les conditions ensoleillées se poursuivront toute la journée. Rafales de vent jusqu'à 13 km/h."));

        weatherDataMap.put("Rabat", new WeatherData("Rabat, MA", 19, 17, "Partiellement nuageux",
                "Conditions partiellement nuageuses. Température autour de 19°C. Vent modéré."));

        weatherDataMap.put("Casablanca", new WeatherData("Casablanca, MA", 18, 16, "Nuageux",
                "Conditions nuageuses toute la journée. Humidité modérée. Pas de pluie attendue."));

        weatherDataMap.put("Marrakech", new WeatherData("Marrakech, MA", 22, 20, "Ensoleillé",
                "Très ensoleillé et chaud. Idéal pour les activités en plein air. Peu de vent."));

        weatherDataMap.put("Agadir", new WeatherData("Agadir, MA", 20, 18, "Ensoleillé",
                "Beau temps prévu. Brises côtières agréables. Parfait pour la plage."));

        weatherDataMap.put("Tanger", new WeatherData("Tanger, MA", 16, 14, "Partiellement nuageux",
                "Conditions mixtes. Quelques nuages. Température fraîche. Vent modéré."));

        weatherDataMap.put("Tétouan", new WeatherData("Tétouan, MA", 15, 13, "Nuageux",
                "Ciel nuageux. Humidité élevée. Possibilité de légères averses."));

        weatherDataMap.put("Meknès", new WeatherData("Meknès, MA", 18, 16, "Ensoleillé",
                "Conditions ensoleillées prévues. Journée agréable. Peu de vent."));

        weatherDataMap.put("Salé", new WeatherData("Salé, MA", 17, 15, "Partiellement nuageux",
                "Partiellement nuageux. Conditions tempérées. Humidité modérée."));

        weatherDataMap.put("Kénitra", new WeatherData("Kénitra, MA", 18, 16, "Ensoleillé",
                "Beau et ensoleillé. Conditions idéales. Vent faible à modéré."));

        weatherDataMap.put("Safi", new WeatherData("Safi, MA", 17, 15, "Partiellement nuageux",
                "Conditions côtières agréables. Vent de mer modéré. Température fraîche."));

        weatherDataMap.put("Essaouira", new WeatherData("Essaouira, MA", 15, 13, "Nuageux",
                "Généralement nuageux. Vent côtier constant. Humidité élevée."));

        weatherDataMap.put("Ouarzazate", new WeatherData("Ouarzazate, MA", 24, 22, "Ensoleillé",
                "Très ensoleillé et chaud. Conditions désertiques. Peu d'humidité."));

        weatherDataMap.put("Ifrane", new WeatherData("Ifrane, MA", 12, 10, "Nuageux",
                "Frais et nuageux. Altitude élevée. Possibilité de pluie légère."));

        weatherDataMap.put("Chefchaouen", new WeatherData("Chefchaouen, MA", 14, 12, "Partiellement nuageux",
                "Conditions montagne. Frais. Possibilité de nuages bas ou brume."));
    }

    private void initializeViews() {
        searchLocation = findViewById(R.id.searchLocation);
        cityName = findViewById(R.id.cityName);
        temperature = findViewById(R.id.temperature);
        weatherDescription = findViewById(R.id.weatherDescription);
        feelsLike = findViewById(R.id.feelsLike);
        detailedDescription = findViewById(R.id.detailedDescription);
        clearBtn = findViewById(R.id.clearBtn);
        weatherIcon = findViewById(R.id.weatherIcon);
        loadingSpinner = findViewById(R.id.loadingSpinner);
    }

    private void setupAutoComplete() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                moroccanCities
        );
        searchLocation.setAdapter(adapter);
    }

    private void setupSearchListeners() {
        searchLocation.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearBtn.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        searchLocation.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCity = (String) parent.getItemAtPosition(position);
            fetchWeather(selectedCity);
        });

        clearBtn.setOnClickListener(v -> {
            searchLocation.setText("");
            cityName.setText("Fès");
            displayWeather("Fès");
        });

        searchLocation.setOnEditorActionListener((v, actionId, event) -> {
            String city = searchLocation.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeather(city);
            }
            return false;
        });
    }

    private void fetchWeather(String city) {
        loadingSpinner.setVisibility(View.VISIBLE);

        // Simule un délai de chargement
        new Thread(() -> {
            try {
                Thread.sleep(800); // Petit délai pour l'effet de chargement
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            runOnUiThread(() -> {
                displayWeather(city);
                loadingSpinner.setVisibility(View.GONE);
            });
        }).start();
    }

    private void displayWeather(String city) {
        WeatherData data = weatherDataMap.get(city);

        if (data != null) {
            cityName.setText(data.cityName);
            temperature.setText(data.temp + "°");
            weatherDescription.setText(data.description);
            feelsLike.setText("Ressenti: " + data.feelsLike + "°C");
            detailedDescription.setText(data.details);
            updateWeatherIcon(data.description);
        } else {
            cityName.setText("Ville non trouvée");
            weatherDescription.setText("Essayez une autre ville");
        }
    }

    private void updateWeatherIcon(String description) {
        description = description.toLowerCase();

        if (description.contains("ensoleillé") || description.contains("sunny")) {
            weatherIcon.setColorFilter(0xFFFFEB3B); // Jaune
        } else if (description.contains("nuageux") || description.contains("cloud")) {
            weatherIcon.setColorFilter(0xFF90CAF9); // Bleu clair
        } else if (description.contains("pluie") || description.contains("rain")) {
            weatherIcon.setColorFilter(0xFF64B5F6); // Bleu
        } else if (description.contains("partiellement")) {
            weatherIcon.setColorFilter(0xFFFDD835); // Orange
        } else {
            weatherIcon.setColorFilter(0xFFFFEB3B); // Jaune par défaut
        }
    }

    // Classe pour stocker les données météo
    private static class WeatherData {
        String cityName;
        int temp;
        int feelsLike;
        String description;
        String details;

        WeatherData(String cityName, int temp, int feelsLike, String description, String details) {
            this.cityName = cityName;
            this.temp = temp;
            this.feelsLike = feelsLike;
            this.description = description;
            this.details = details;
        }
    }
}