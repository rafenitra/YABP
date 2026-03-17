package com.aryproject.yabp.extractor;

import org.schabi.newpipe.extractor.downloader.Downloader;
import org.schabi.newpipe.extractor.downloader.Request;
import org.schabi.newpipe.extractor.downloader.Response;
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Dns;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;

public class DownloadImpl extends Downloader {

    private static  DownloadImpl instance;
    private final OkHttpClient client;

    public OkHttpClient getClient() {
        return client;
    }
    private DownloadImpl() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30,TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                // ✅ Force IPv4 → évite les CDN googlevideo.com non résolvables en IPv6
                .dns(hostname -> {
                    List<InetAddress> addresses = Dns.SYSTEM.lookup(hostname);
                    List<InetAddress> ipv4Only = new ArrayList<>();
                    for (InetAddress addr : addresses) {
                        if (addr instanceof Inet4Address) {
                            ipv4Only.add(addr);
                        }
                    }
                    return ipv4Only.isEmpty() ? addresses : ipv4Only;
                })
                .followRedirects(true)
                .followSslRedirects(true)
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    okhttp3.Request.Builder newRequest = original.newBuilder();
                    if (original.header("User-Agent") == null) {
                        newRequest.header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36");
                    }
                    if (original.header("Accept-Language") == null) {
                        newRequest.header("Accept-Language", "fr-FR,fr;q=0.9,en;q=0.8");
                    }
                    return chain.proceed(newRequest.build());
                })
                .build();
    }

    public  static DownloadImpl getInstance(){
        if(instance == null){
            instance = new DownloadImpl();
        }
        return instance;
    }

    @Override
    public Response execute(Request request) throws IOException, ReCaptchaException {
        final okhttp3.Request.Builder builder = new okhttp3.Request.Builder()
                .url(request.url());

        //  Gestion correcte du body selon la méthode HTTP
        final byte[] dataToSend = request.dataToSend();

        if (request.httpMethod().equals("POST")) {
            okhttp3.RequestBody requestBody;
            if (dataToSend != null && dataToSend.length > 0) {
                requestBody = okhttp3.RequestBody.create(dataToSend);
            } else {
                // POST sans body → body vide obligatoire pour OkHttp
                requestBody = okhttp3.RequestBody.create(new byte[0]);
            }
            builder.method("POST", requestBody);
        } else {
            // GET, HEAD, etc. → pas de body
            builder.method(request.httpMethod(), null);
        }

        //Ajout les headers
        final Map<String, List<String>> headers = request.headers();

        for(final Map.Entry<String, List<String>> header : headers.entrySet()){
            final  String headerName = header.getKey();
            final List<String> headerValueList = header.getValue();

            if(headerValueList.size() > 1){
                builder.removeHeader(headerName);
                for (final String headerValue : headerValueList){
                    builder.addHeader(headerName, headerValue);
                }
            } else if (headerValueList.size() == 1) {
                builder.header(headerName, headerValueList.get(0));
            }
        }

        //exécuter la requête
        final okhttp3.Response okResponse = client.newCall(builder.build()).execute();

        //vérifie recaptcha
        if(okResponse.code() == 429){
            throw new ReCaptchaException("ReCaptcha challenge requested", request.url());
        }

        //Extraction du body
        String responseBody = null;
        final ResponseBody body = okResponse.body();
        if(body != null){
            responseBody = body.string();
        }


        //construction de la reponse newPipe

        return  new Response(
                okResponse.code(),
                okResponse.message(),
                okResponse.headers().toMultimap(),
                responseBody,
                okResponse.request().url().toString()
        );
    }
}
