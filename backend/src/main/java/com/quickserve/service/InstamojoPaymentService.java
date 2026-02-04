package com.quickserve.service;

import okhttp3.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class InstamojoPaymentService {

    @Value("${instamojo.api.key}")
    private String apiKey;
    
    @Value("${instamojo.auth.token}")
    private String authToken;
    
    @Value("${instamojo.api.url}")
    private String apiUrl;
    
    @Value("${instamojo.redirect.url}")
    private String redirectUrl;
    
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper(); // Jackson instead of Gson
    
    public Map<String, Object> createPaymentRequest(
        String amount, String purpose, String buyerName, 
        String email, String phone
    ) throws IOException {
        
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("purpose", purpose);
        requestBody.put("amount", amount);
        requestBody.put("buyer_name", buyerName);
        requestBody.put("email", email);
        requestBody.put("phone", phone);
        requestBody.put("redirect_url", redirectUrl);
        requestBody.put("send_email", "False");
        requestBody.put("send_sms", "False");
        
        String jsonBody = mapper.writeValueAsString(requestBody); // Jackson
        
        RequestBody body = RequestBody.create(
            jsonBody, MediaType.parse("application/json")
        );
        
        Request request = new Request.Builder()
            .url(apiUrl + "/payment-requests/")
            .addHeader("X-Api-Key", apiKey)
            .addHeader("X-Auth-Token", authToken)
            .post(body)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            JsonNode jsonResponse = mapper.readTree(responseBody); // Jackson
            
            Map<String, Object> result = new HashMap<>();
            
            if (jsonResponse.get("success").asBoolean()) {
                JsonNode paymentRequest = jsonResponse.get("payment_request");
                result.put("success", true);
                result.put("paymentUrl", paymentRequest.get("longurl").asText());
                result.put("paymentId", paymentRequest.get("id").asText());
            } else {
                result.put("success", false);
                result.put("message", "Payment creation failed");
            }
            
            return result;
        }
    }
}
