package com.libraryguy.auth.service;

import com.libraryguy.auth.exception.SignupException;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class SupabaseSignupService {

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String anonKey;

    SupabaseSignupService(String supabaseUrl, String anonKey) {
        this(supabaseUrl, anonKey, Duration.ofSeconds(2), Duration.ofSeconds(3));
    }

    SupabaseSignupService(String supabaseUrl, String anonKey, RestClient restClient) {
        this.restClient = restClient;
        this.supabaseUrl = supabaseUrl;
        this.anonKey = anonKey;
    }

    @Autowired
    public SupabaseSignupService(
            @Value("${supabase.auth.url:http://127.0.0.1:54321}") String supabaseUrl,
            @Value("${supabase.auth.anon-key:}") String anonKey,
            @Value("${supabase.auth.connect-timeout:2s}") Duration connectTimeout,
            @Value("${supabase.auth.read-timeout:3s}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
        this.supabaseUrl = supabaseUrl;
        this.anonKey = anonKey;
    }

    public void signup(String email, String password) {
        if (anonKey.isBlank()) {
            throw SignupException.providerNotConfigured();
        }

        try {
            ResponseEntity<Void> response = restClient.post()
                    .uri(supabaseUrl + "/auth/v1/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("apikey", anonKey)
                    .body(Map.of("email", email, "password", password))
                    .retrieve()
                    .toBodilessEntity();
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw SignupException.providerUnavailable();
            }
        } catch (RestClientResponseException exception) {
            HttpStatusCode statusCode = exception.getStatusCode();
            if (statusCode.value() == 400 || statusCode.value() == 422) {
                throw SignupException.requestRejected();
            }
            throw SignupException.providerUnavailable();
        } catch (RestClientException exception) {
            throw SignupException.providerUnavailable();
        }
    }
}
