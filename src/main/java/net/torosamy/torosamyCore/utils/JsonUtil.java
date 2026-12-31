package net.torosamy.torosamyCore.utils;

import com.google.gson.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;

public final class JsonUtil {
    private JsonUtil() {
    }


    public static @Nullable JsonObject getRoot(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonElement parsed = JsonParser.parseString(json);
            return parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
        } catch (Exception exception) {
            return null;
        }
    }

    public static @Nullable JsonObject getRoot(byte @NonNull [] message) {
        String json = new String(message, StandardCharsets.UTF_8);
        if (json.isBlank()) {
            return null;
        }

        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                return null;
            }
            return parsed.getAsJsonObject();
        } catch (Exception exception) {
            return null;
        }
    }

    public static @Nullable JsonElement getElement(JsonObject object, String key) {
        if (object == null || !object.has(key)) {
            return null;
        }

        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? null : element;
    }

    public static @Nullable String readString(JsonObject object, String key) {
        JsonElement element = getElement(object, key);
        if (element == null || !element.isJsonPrimitive()) {
            return null;
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();
        return primitive.isString() ? primitive.getAsString() : null;
    }

    public static @Nullable Boolean readBoolean(JsonObject object, String key) {
        JsonElement element = getElement(object, key);
        if (element == null || !element.isJsonPrimitive()) {
            return null;
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();
        return primitive.isBoolean() ? primitive.getAsBoolean() : null;
    }


    public static @Nullable Double readNumber(JsonObject object, String key) {
        JsonElement element = getElement(object, key);
        if (element == null || !element.isJsonPrimitive()) {
            return null;
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (!primitive.isNumber()) {
            return null;
        }

        double value = primitive.getAsDouble();
        return Double.isFinite(value) ? value : null;
    }


    public static @Nullable JsonObject readObject(JsonObject object, String key) {
        JsonElement element = getElement(object, key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
    }

    public static @Nullable JsonArray readArray(JsonObject object, String key) {
        JsonElement element = getElement(object, key);
        return element != null && element.isJsonArray() ? element.getAsJsonArray() : null;
    }
}
