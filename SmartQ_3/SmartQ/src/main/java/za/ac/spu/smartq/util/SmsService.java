package za.ac.spu.smartq.util;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class SmsService {

    private static final String USERNAME = "sandbox";
    private static final String API_KEY = "YOUR_AFRICASTALKING_SANDBOX_API_KEY";
    private static final String ENDPOINT = "https://api.sandbox.africastalking.com/version1/messaging";

    public static boolean sendSms(String phoneNumber, String message) {
        try {
            String body = "username=" + enc(USERNAME)
                    + "&to=" + enc(phoneNumber)
                    + "&message=" + enc(message);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .header("apiKey", API_KEY)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("SmsService: " + response.statusCode() + " " + response.body());
            return response.statusCode() == 200 || response.statusCode() == 201;
        } catch (Exception e) {
            System.err.println("SmsService: " + e.getMessage());
            return false;
        }
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
