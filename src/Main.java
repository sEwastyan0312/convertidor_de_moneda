import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;






public class Main {

    private static final String API_KEY = "a1a5dfa25f18fe41b1c76771";
    private static final String API_URL = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/latest/";

    private static final String[] MONEDAS = {"ARS", "BOB", "BRL", "CLP", "COP", "USD"};
    private static final String[] NOMBRES = {
            "Peso argentino", "Boliviano boliviano", "Real brasileño",
            "Peso chileno", "Peso colombiano", "Dólar estadounidense"
    };

    private HttpClient crearCliente() {
        return HttpClient.newHttpClient();
    }

    private HttpRequest crearSolicitud(String monedaBase) {
        return HttpRequest.newBuilder()
                .uri(URI.create(API_URL + monedaBase))
                .GET()
                .build();
    }

    private String obtenerRespuesta(HttpClient cliente, HttpRequest solicitud) {
        try {
            HttpResponse<String> respuesta = cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() != 200) throw new RuntimeException("Error HTTP: " + respuesta.statusCode());
            return respuesta.body();
        } catch (Exception e) {
            throw new RuntimeException("Error API: " + e.getMessage());
        }
    }

    private double extraerTasa(String json, String monedaDestino) {
        JsonObject objeto = JsonParser.parseString(json).getAsJsonObject();
        JsonObject tasas = objeto.getAsJsonObject("conversion_rates");
        return tasas.get(monedaDestino).getAsDouble();
    }

    private boolean esMonedaValida(String codigo) {
        for (String m : MONEDAS) {
            if (m.equalsIgnoreCase(codigo)) return true;
        }
        return false;
    }

    public double convertir(String origen, String destino, double monto) {
        if (!esMonedaValida(origen) || !esMonedaValida(destino))
            throw new IllegalArgumentException("Moneda no soportada. Usá: ARS, BOB, BRL, CLP, COP o USD.");
        String json = obtenerRespuesta(crearCliente(), crearSolicitud(origen.toUpperCase()));
        return monto * extraerTasa(json, destino.toUpperCase());
    }

    public static void main(String[] args) {
        Main conversor = new Main();
        Scanner scanner = new Scanner(System.in);

        System.out.println("==============================================");
        System.out.println("       CONVERSOR DE MONEDAS — AluraLatam      ");
        System.out.println("==============================================");
        System.out.println("\nMonedas disponibles:");
        for (int i = 0; i < MONEDAS.length; i++)
            System.out.printf("  %s - %s%n", MONEDAS[i], NOMBRES[i]);

        System.out.print("\nMoneda de origen  (ej: USD): ");
        String origen = scanner.nextLine().toUpperCase();
        System.out.print("Moneda de destino (ej: ARS): ");
        String destino = scanner.nextLine().toUpperCase();
        System.out.print("Monto a convertir: ");
        double monto = Double.parseDouble(scanner.nextLine());

        try {
            double resultado = conversor.convertir(origen, destino, monto);
            System.out.printf("%nResultado: %.2f %s = %.2f %s%n", monto, origen, resultado, destino);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        scanner.close();
    }
}