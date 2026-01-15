package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication(scanBasePackages = "org.example")
@RestController
public class WorkingClient {

    public static void main(String[] args) {
        SpringApplication.run(WorkingClient.class, args);
    }

    @GetMapping("/ping")
    public String ping() {
        return "🏓 pong";
    }

    //curl -vk --cert-type P12 --cert client.p12:changeit https://localhost:8443/api/hello
    @GetMapping("/test-mtls")
    public String testMTLS() {
        try {
            javax.net.ssl.HttpsURLConnection.setDefaultHostnameVerifier(
                    (hostname, session) -> true
            );

            javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[]{
                    new javax.net.ssl.X509TrustManager() {
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) { }
                        public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) { }
                    }
            };

            javax.net.ssl.SSLContext sc = javax.net.ssl.SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            javax.net.ssl.HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            // Тестируем подключение
            org.springframework.web.client.RestTemplate rt = new org.springframework.web.client.RestTemplate();
            String response = rt.getForObject("https://localhost:8443/api/hello", String.class);

            return "✅ mTLS работает! Ответ сервера: " + response;

        } catch (Exception e) {
            return "❌ Ошибка mTLS: " + e.getMessage();
        }
    }

    @GetMapping("/")
    public String home() {
        return """
            <h1>Рабочий mTLS Клиент</h1>
            <p><a href="/ping">/ping</a> - Проверка работы</p>
            <p><a href="/test-mtls">/test-mtls</a> - Тест mTLS соединения</p>
            """;
    }
}