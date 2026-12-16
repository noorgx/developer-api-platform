package dev.lanefield.api.auth;

/** The caller, resolved from an API key or an OAuth2 token. */
public record Account(String id, String plan) {}
