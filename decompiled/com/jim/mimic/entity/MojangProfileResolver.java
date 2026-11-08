/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.jim.mimic.entity;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class MojangProfileResolver {
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
    private static final String PROFILE_ENDPOINT = "https://api.mojang.com/users/profiles/minecraft/";
    private static final String SESSION_PROFILE_ENDPOINT = "https://sessionserver.mojang.com/session/minecraft/profile/";

    private MojangProfileResolver() {
    }

    public static CompletableFuture<ResolvedProfile> resolve(String suppliedUsername) {
        String username = MojangProfileResolver.sanitizeUsername(suppliedUsername);
        if (username == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Invalid Minecraft username."));
        }
        String encodedUsername = URLEncoder.encode(username, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(PROFILE_ENDPOINT + encodedUsername)).timeout(Duration.ofSeconds(10L)).header("Accept", "application/json").GET().build();
        return ((CompletableFuture)HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
            int statusCode = response.statusCode();
            String responseBody = (String)response.body();
            if (statusCode == 204 || statusCode == 404 || responseBody == null || responseBody.isBlank()) {
                throw new IllegalArgumentException("No Minecraft Java profile exists for username " + username);
            }
            if (statusCode < 200 || statusCode >= 300) {
                throw new IllegalStateException("Mojang profile request failed with HTTP " + statusCode);
            }
            JsonObject json = JsonParser.parseString((String)responseBody).getAsJsonObject();
            UUID uuid = MojangProfileResolver.parseMojangUuid(json.get("id").getAsString());
            String resolvedName = json.get("name").getAsString();
            return new BasicProfile(uuid, resolvedName);
        })).thenCompose(MojangProfileResolver::fetchTextureProfile);
    }

    private static String sanitizeUsername(String suppliedUsername) {
        if (suppliedUsername == null) {
            return null;
        }
        String username = suppliedUsername.trim();
        if (!username.matches("^[A-Za-z0-9_]{1,16}$")) {
            return null;
        }
        return username;
    }

    private static UUID parseMojangUuid(String undashedUuid) {
        String cleaned = undashedUuid.replace("-", "").toLowerCase(Locale.ROOT);
        if (cleaned.length() != 32) {
            throw new IllegalArgumentException("Mojang returned an invalid UUID: " + undashedUuid);
        }
        String dashed = cleaned.substring(0, 8) + "-" + cleaned.substring(8, 12) + "-" + cleaned.substring(12, 16) + "-" + cleaned.substring(16, 20) + "-" + cleaned.substring(20);
        return UUID.fromString(dashed);
    }

    private static CompletableFuture<ResolvedProfile> fetchTextureProfile(BasicProfile basicProfile) {
        String undashedUuid = basicProfile.uuid().toString().replace("-", "");
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(SESSION_PROFILE_ENDPOINT + undashedUuid + "?unsigned=false")).timeout(Duration.ofSeconds(10L)).header("Accept", "application/json").GET().build();
        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
            int statusCode = response.statusCode();
            String responseBody = (String)response.body();
            if (statusCode < 200 || statusCode >= 300 || responseBody == null || responseBody.isBlank()) {
                throw new IllegalStateException("Mojang texture-profile request failed with HTTP " + statusCode);
            }
            JsonObject json = JsonParser.parseString((String)responseBody).getAsJsonObject();
            if (!json.has("properties") || !json.get("properties").isJsonArray()) {
                throw new IllegalStateException("Mojang profile contained no texture properties.");
            }
            String textureValue = "";
            String textureSignature = "";
            for (JsonElement propertyElement : json.getAsJsonArray("properties")) {
                JsonObject property = propertyElement.getAsJsonObject();
                if (!property.has("name") || !property.get("name").getAsString().equals("textures")) continue;
                textureValue = property.has("value") ? property.get("value").getAsString() : "";
                String string = textureSignature = property.has("signature") ? property.get("signature").getAsString() : "";
                break;
            }
            if (textureValue.isBlank()) {
                throw new IllegalStateException("Mojang profile contained no skin texture value.");
            }
            return new ResolvedProfile(basicProfile.uuid(), basicProfile.username(), textureValue, textureSignature);
        });
    }

    private record BasicProfile(UUID uuid, String username) {
    }

    public record ResolvedProfile(UUID uuid, String username, String textureValue, String textureSignature) {
    }
}
