package services;

import burp.api.montoya.http.message.HttpRequestResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NoteTemplate {
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile(
            "\\{(host|path|method|status|url|date|time)}",
            Pattern.CASE_INSENSITIVE
    );
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private NoteTemplate() {
    }

    public static String render(String template, HttpRequestResponse requestResponse, LocalDateTime now) {
        if (template == null || template.isEmpty() || requestResponse == null) {
            return template;
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String value = valueFor(matcher.group(1).toLowerCase(Locale.ROOT), requestResponse, now);
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private static String valueFor(String placeholder, HttpRequestResponse requestResponse, LocalDateTime now) {
        try {
            return switch (placeholder) {
                case "host" -> requestResponse.request().httpService().host();
                case "path" -> requestResponse.request().path();
                case "method" -> requestResponse.request().method();
                case "status" -> requestResponse.hasResponse()
                        ? String.valueOf(requestResponse.response().statusCode())
                        : "";
                case "url" -> requestResponse.request().url();
                case "date" -> DATE_FORMAT.format(now);
                case "time" -> TIME_FORMAT.format(now);
                default -> "{" + placeholder + "}";
            };
        } catch (RuntimeException e) {
            return "";
        }
    }
}
