import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

public class ImcServer {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/calcular", new ImcHandler());
        server.createContext("/", new StaticFileHandler());
        server.start();
        System.out.println("=================================");
        System.out.println("  Servidor iniciado com sucesso!");
        System.out.println("  Acesse: http://localhost:8080");
        System.out.println("=================================");
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File file = new File("frontend" + path);
            if (!file.exists() || file.isDirectory()) {
                String body = "404 - Nao encontrado";
                exchange.sendResponseHeaders(404, body.length());
                exchange.getResponseBody().write(body.getBytes());
                exchange.close();
                return;
            }

            String contentType = "text/html; charset=UTF-8";
            if (path.endsWith(".css"))  contentType = "text/css; charset=UTF-8";
            else if (path.endsWith(".js")) contentType = "application/javascript; charset=UTF-8";
            else if (path.endsWith(".png")) contentType = "image/png";

            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        }
    }

    static class ImcHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQuery(query);

            try {
                double peso   = Double.parseDouble(params.getOrDefault("peso", ""));
                double altura = Double.parseDouble(params.getOrDefault("altura", ""));

                if (peso <= 0 || altura <= 0) throw new IllegalArgumentException();

                double imc = peso / (altura * altura);
                String classificacao = classificar(imc);
                String categoria     = categoria(imc);

                String json = String.format(
                    Locale.US,
                    "{\"imc\":%.2f,\"classificacao\":\"%s\",\"categoria\":\"%s\"}",
                    imc, classificacao, categoria
                );

                byte[] bytes = json.getBytes("UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            } catch (Exception e) {
                String error = "{\"erro\":\"Parametros invalidos. Informe peso e altura.\"}";
                byte[] bytes = error.getBytes("UTF-8");
                exchange.sendResponseHeaders(400, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
            exchange.close();
        }

        private Map<String, String> parseQuery(String query) {
            Map<String, String> map = new HashMap<>();
            if (query == null) return map;
            for (String pair : query.split("&")) {
                String[] kv = pair.split("=");
                if (kv.length == 2) map.put(kv[0], URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8));
            }
            return map;
        }

        private String classificar(double imc) {
            if (imc < 18.5) return "Abaixo do peso";
            if (imc < 25.0) return "Peso normal";
            if (imc < 30.0) return "Sobrepeso";
            if (imc < 35.0) return "Obesidade Grau I";
            if (imc < 40.0) return "Obesidade Grau II";
            return "Obesidade Grau III";
        }

        private String categoria(double imc) {
            if (imc < 18.5) return "underweight";
            if (imc < 25.0) return "normal";
            if (imc < 30.0) return "overweight";
            if (imc < 35.0) return "obese1";
            if (imc < 40.0) return "obese2";
            return "obese3";
        }
    }
}
