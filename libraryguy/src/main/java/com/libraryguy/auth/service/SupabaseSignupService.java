package com.libraryguy.auth.service;

import com.libraryguy.auth.exception.SignupException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class SupabaseSignupService {

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String anonKey;

    public SupabaseSignupService(
            @Value("${supabase.auth.url:http://127.0.0.1:54321}") String supabaseUrl,
            @Value("${supabase.auth.anon-key:}") String anonKey) {
        this.restClient = RestClient.create();
        this.supabaseUrl = supabaseUrl;
        this.anonKey = anonKey;
    }

    public void signup(String email, String password) {
        if (anonKey.isBlank()) {
            throw SignupException.providerNotConfigured();
        }

        try {
            restClient.post()
                    .uri(supabaseUrl + "/auth/v1/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("apikey", anonKey)
                    .body(Map.of("email", email, "password", password))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 400
                    || exception.getStatusCode().value() == 422) {
                throw SignupException.requestRejected();
            }
            throw SignupException.providerUnavailable();
        } catch (RestClientException exception) {
            throw SignupException.providerUnavailable();
        }
    }
}
