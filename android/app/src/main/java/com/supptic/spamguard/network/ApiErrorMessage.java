package com.supptic.spamguard.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;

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
                String text = primitiveText(message);
                if (text != null) {
                    return text;
                }
                JsonElement detail = object.get("detail");
                text = primitiveText(detail);
                if (text != null) {
                    return text;
                }
                if (detail != null && detail.isJsonArray()) {
                    text = validationDetails(detail.getAsJsonArray());
                    if (text != null) {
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
        String detail = failure.getMessage();
        return failure.getClass().getSimpleName()
                + (detail == null || detail.trim().isEmpty() ? "" : ": " + detail);
    }

    private static String primitiveText(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) {
            return null;
        }
        String text = element.getAsString().trim();
        return text.isEmpty() ? null : text;
    }

    private static String validationDetails(JsonArray details) {
        StringBuilder message = new StringBuilder();
        for (JsonElement detail : details) {
            if (!detail.isJsonObject()) {
                continue;
            }
            String item = primitiveText(detail.getAsJsonObject().get("msg"));
            if (item != null) {
                if (message.length() > 0) {
                    message.append("; ");
                }
                message.append(item);
            }
        }
        return message.length() == 0 ? null : message.toString();
    }
}
