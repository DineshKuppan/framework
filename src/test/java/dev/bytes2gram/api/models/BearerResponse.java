package dev.bytes2gram.api.models;

public record BearerResponse(boolean authenticated, String token) {}
