package dev.lanefield.api.webhooks;

/** Test access to package-private helpers. */
public final class DispatcherAccess {
    private DispatcherAccess() {}

    public static long backoff(int attempt) {
        return Dispatcher.backoffSeconds(attempt);
    }
}
