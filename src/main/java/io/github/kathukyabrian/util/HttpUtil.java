package io.github.kathukyabrian.util;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.Map;

public class HttpUtil {
    private static final OkHttpClient client = new OkHttpClient();

    public static String post(String url, String body, Map<String, String> headerMap, MediaType mediaType) throws IOException {
        RequestBody requestBody = RequestBody.create(body, mediaType);

        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .post(requestBody);

        for (Map.Entry<String, String> pair : headerMap.entrySet()) {
            requestBuilder.addHeader(pair.getKey(), pair.getValue());
        }

        Request request = requestBuilder.build();

        return getResponse(request);
    }

    public static String get(String url, Map<String, String> headerMap, MediaType mediaType) throws IOException {
        Request.Builder requestBuilder = new Request.Builder()
                .url(url);

        for (Map.Entry<String, String> pair : headerMap.entrySet()) {
            requestBuilder.addHeader(pair.getKey(), pair.getValue());
        }

        Request request = requestBuilder
                .get()
                .build();

        return getResponse(request);
    }

    private static String getResponse(Request request) throws IOException {
        try (Response response = client.newCall(request).execute()) {
            return response.body().string();
        }
    }
}
