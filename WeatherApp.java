import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherApp extends JFrame {

    private static final String API_KEY = "0fa2bc6a87219ed75c6c82d41728c5bc";

    private JTextField cityField;
    private JTextArea resultArea;
    private JButton button;

    public WeatherApp() {
        setTitle("Weather App");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        // UI Elements
        JLabel label = new JLabel("Enter City:");
        cityField = new JTextField(20);
        button = new JButton("Get Weather");
        resultArea = new JTextArea(10, 30);
        resultArea.setEditable(false);

        // Button click event
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String city = cityField.getText().trim();
                if (!city.isEmpty()) {
                    fetchWeather(city);
                }
            }
        });

        // Add components to frame
        add(label);
        add(cityField);
        add(button);
        add(new JScrollPane(resultArea));

        setVisible(true);
    }

    // Fetch weather from API and display the result
    private void fetchWeather(String city) {
        try {
            // Construct API URL
            String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            // Read the response
            BufferedReader reader;

            if (conn.getResponseCode() == 200) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            } else {
                reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            }

            StringBuilder jsonResponse = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonResponse.append(line);
            }
            reader.close();

            // Extract values manually (without using a JSON library)
            String response = jsonResponse.toString();

            // Check if the response contains the expected data
            if (response.contains("\"name\":\"")) {
                String cityName = extractValue(response, "\"name\":\"", "\"");
                String description = extractValue(response, "\"description\":\"", "\"");
                String temp = extractValue(response, "\"temp\":", ",");
                String humidity = extractValue(response, "\"humidity\":", ",");
                String windSpeed = extractValue(response, "\"speed\":", ",");

                // Display the weather data
                resultArea.setText(
                        "Weather in: " + cityName +
                                "\nDescription: " + description +
                                "\nTemperature: " + temp + "°C" +
                                "\nHumidity: " + humidity + "%" +
                                "\nWind Speed: " + windSpeed + " m/s"
                );
            } else {
                resultArea.setText("Error: City not found or invalid response.");
            }

        } catch (Exception e) {
            resultArea.setText("Error: Unable to fetch weather data.");
            e.printStackTrace();
        }
    }

    // Helper method to extract value from JSON response (manually)
    private String extractValue(String response, String key, String delimiter) {
        int start = response.indexOf(key) + key.length();
        int end = response.indexOf(delimiter, start);
        return response.substring(start, end);
    }

    // Main method to run the application
    public static void main(String[] args) {
        new WeatherApp();
    }
}
