import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(8011)) {
            System.out.println("Servidor iniciado en puerto 8011...");

            while (true) {
                var socket = server.accept();
                System.out.println("Cliente conectado");
                new Thread(() -> handleClient(socket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try {
            var os = socket.getOutputStream();
            var is = socket.getInputStream();
            var writer = new BufferedWriter(new OutputStreamWriter(os));
            var reader = new BufferedReader(new InputStreamReader(is));

            // Leer primera línea HTTP
            String firstLine = reader.readLine();
            if (firstLine == null || firstLine.isEmpty()) {
                return;
            }
            
            System.out.println(firstLine);
            
            // Extraer ruta
            String[] parts = firstLine.split(" ");
            String path = parts.length > 1 ? parts[1] : "/";
            
            // Saltar headers
            String line;
            while ((line = reader.readLine()) != null && !line.isEmpty()) {
                // Solo leer headers sin procesarlos
            }

            // Determinar respuesta
            String response;
            String contentType = "text/html";
            
            if (path.equals("/style.css")) {
                // Servir CSS
                try {
                    response = Files.readString(Paths.get("style.css"));
                    contentType = "text/css";
                } catch (IOException e) {
                    response = "/* CSS no encontrado */";
                }
            } else {
                // Para cualquier otra ruta, mostrar login
                try {
                    response = Files.readString(Paths.get("login.html"));
                } catch (IOException e) {
                    response = "<h1>Error: No se encontró login.html</h1>";
                }
            }

            // Enviar respuesta
            writer.write("HTTP/1.1 200 OK\r\n");
            writer.write("Content-Type: " + contentType + "\r\n");
            writer.write("Content-Length: " + response.getBytes().length + "\r\n");
            writer.write("Connection: close\r\n");
            writer.write("\r\n");
            writer.write(response);
            writer.flush();
            
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}