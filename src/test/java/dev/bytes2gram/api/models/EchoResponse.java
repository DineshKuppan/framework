package dev.bytes2gram.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;

/** httpbin's echo of a request sent to {@code /anything}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EchoResponse(String method, String url, Map<String, String> headers, Book json) {}
