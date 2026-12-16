package dev.lanefield.api.support;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ErrorReportValve;

/**
 * Tomcat rejects some requests before Spring sees them (for example a header value that breaks
 * RFC 9112). Its default report is an HTML page; this one answers problem+json instead.
 */
public class ProblemReportValve extends ErrorReportValve {
    @Override
    protected void report(Request request, Response response, Throwable t) {
        int status = response.getStatus();
        if (status < 400 || response.getContentWritten() > 0 || response.isCommitted()) return;
        String body = "{\"type\":\"https://developers.lanefield.example/errors/bad-request\",\"title\":\"Bad Request\",\"status\":" + status
                + ",\"detail\":\"The request was rejected before it reached the API.\"}";
        try {
            response.setContentType("application/problem+json");
            response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            response.finishResponse();
        } catch (IOException | IllegalStateException ignored) {
            // The connection is already gone; nothing more to send.
        }
    }
}
