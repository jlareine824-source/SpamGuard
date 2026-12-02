package com.supptic.spamguard.network;

import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import okhttp3.ResponseBody;
import retrofit2.Response;

public final class ApiErrorMessage {
    private ApiErrorMessage() {
    }

    public static String from(Response<?> response) {
        String fallback = "Le serveur a répondu avec le code HTTP " + response.code() + ".";
        ResponseBody errorBody = response.errorBody();
        if (errorBody == null) {
            return fallback;
        }

        try {
            JsonElement payload = JsonParser.parseString(errorBody.string());
            if (payload.isJsonObject()) {
                JsonObject object = payload.getAsJsonObject();
                JsonElement message = object.get("message");
                if (message != null && message.isJsonPrimitive()) {
                    String text = message.getAsString().trim();
                    if (!text.isEmpty()) {
                        return text;
                    }
                }
            }
        } catch (IOException | JsonParseException exception) {
            return fallback;
        }
        return fallback;
    }

    public static String from(Throwable failure) {
        if (failure instanceof UnknownHostException || failure instanceof ConnectException) {
            return "Impossible de joindre l’API. Vérifiez qu’elle est lancée et que son adresse est correcte.";
        }
        if (failure instanceof SocketTimeoutException) {
            return "Le délai de réponse de l’API est dépassé. Réessayez.";
        }
        String detail = failure.getLocalizedMessage();
        if (detail == null || detail.trim().isEmpty()) {
            return "Une erreur réseau empêche de contacter l’API.";
        }
        return "Erreur réseau : " + detail;
    }
}
