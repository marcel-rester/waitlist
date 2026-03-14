import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class MDAIServer {

    // Thread-sichere Liste für öffentliche Anzeige
    private static final List<String> publicWaitlist = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(80), 0);
        
        server.createContext("/", new MainHandler());
        server.createContext("/join", new JoinHandler());
        server.createContext("/start.png", new ImageHandler("start.png"));
	server.createContext("/download.png", new ImageHandler("download.png"));
	server.createContext("/output.png", new ImageHandler("output.png"));

        server.setExecutor(null);
        System.out.println("MDAI 2026 läuft auf http://178.104.0");
        server.start();
    }

    static class MainHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            StringBuilder userListHtml = new StringBuilder();
            if (publicWaitlist.isEmpty()) {
                userListHtml.append("<li style='color:#94a3b8; font-style:italic;'>Noch keine Einträge. Sei der Erste!</li>");
            } else {
                for (String user : publicWaitlist) {
                    userListHtml.append("<li>").append(user).append("</li>");
                }
            }

            String response = "<!DOCTYPE html>\n" +
                "<html lang='de'>\n" +
                "<head>\n" +
                "    <meta charset='UTF-8'>\n" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
                "    <style>\n" +
                "        :root { --accent: #00c3f5; --bg: #020617; --glass: rgba(30, 41, 59, 0.7); }\n" +
                "        body { font-family: 'Inter', system-ui, sans-serif; background: var(--bg); color: #f8fafc; margin: 0; padding: 20px; display: flex; flex-direction: column; align-items: center; }\n" +
                "        .container { max-width: 800px; background: var(--glass); backdrop-filter: blur(10px); padding: 40px; border-radius: 24px; border: 1px solid rgba(255,255,255,0.1); box-shadow: 0 25px 50px -12px rgba(0,0,0,0.5); text-align: center; }\n" +
                "        h1 { font-size: 3rem; margin: 0; background: linear-gradient(to right, #fff, var(--accent)); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }\n" +
                "        .badge { background: #00c3f522; color: var(--accent); padding: 4px 12px; border-radius: 99px; font-size: 0.8rem; font-weight: bold; border: 1px solid var(--accent); }\n" +
                "        img { width: 100%; border-radius: 16px; margin: 25px 0; border: 1px solid rgba(255,255,255,0.1); }\n" +
                "        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin: 30px 0; }\n" +
                "        .feature { background: rgba(255,255,255,0.03); padding: 15px; border-radius: 12px; border: 1px solid rgba(255,255,255,0.05); text-align: left; font-size: 0.9rem; }\n" +
                "        .roadmap { background: rgba(0, 195, 245, 0.1); padding: 20px; border-radius: 12px; margin: 20px 0; border-left: 4px solid var(--accent); text-align: left; }\n" +
                "        .waitlist-section { margin-top: 40px; padding-top: 30px; border-top: 1px solid rgba(255,255,255,0.1); }\n" +
                "        input { background: #0f172a; border: 1px solid #334155; color: white; padding: 12px; border-radius: 8px; width: 250px; margin: 5px; }\n" +
                "        button { background: var(--accent); color: #020617; border: none; padding: 12px 24px; border-radius: 8px; font-weight: bold; cursor: pointer; transition: transform 0.2s; }\n" +
                "        button:hover { transform: scale(1.05); }\n" +
                "        .public-list { margin-top: 30px; text-align: left; background: rgba(0,0,0,0.2); padding: 20px; border-radius: 12px; }\n" +
                "        .public-list ul { list-style: none; padding: 0; max-height: 200px; overflow-y: auto; }\n" +
                "        .public-list li { padding: 8px 0; border-bottom: 1px solid rgba(255,255,255,0.05); font-family: monospace; font-size: 0.85rem; }\n" +
                "        .footer { margin-top: 40px; font-size: 0.8rem; color: #64748b; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class='container'>\n" +
                "        <span class='badge'>Project 2026</span>\n" +
                "        <h1>MDAI</h1>\n" +
                "        <p style='color:#94a3b8'>KI-Massen-Analyse ohne Barrieren 🚀 DACH-Hosting</p>\n" +
                "        \n" +
                "        <img src='/start.png' alt='MDAI Preview'>\n" +
		"        <img src='/download.png' alt='MDAI Preview'>\n" +
		"        <img src='/output.png' alt='MDAI Preview'>\n" +
                "        \n" +
                "        <div class='grid'>\n" +
                "            <div class='feature'><b>⚡ Radikal einfach</b>Asynchroner einzelner HTTP-Request für hunderte sauber formatierte Markdown-Texte. Kein Login erforderlich.</div>\n" +
                "            <div class='feature'><b>🛡️ Keine Daten außerhalb Europas</b>100% DACH. Niedrige Latenz in Mitteleuropa.</div>\n" +
 "<div class='feature'><b>🎯 Echte Intelligenz</b>Automatische Chancen/Risiken-Analyse & striktes Wortlimit.</div>\n" +
                "            <div class='feature'><b>☕ Fair-Use</b>Kostenlos nutzbar. Spendenbasis für Serverkosten.</div>\n" +
                "        </div>\n" +
                "\n" +
                "        <div class='roadmap'>\n" +
                "            📅 <b>01.04.2026:</b> Open Beta Launch<br>\n" +
                "            📅 <b>01.06.2026:</b> Global Release\n" +
                "        </div>\n" +
                "\n" +
                "        <div class='waitlist-section'>\n" +
                "            <h3>Jetzt eintragen</h3>\n" +
                "            <form action='/join' method='POST'>\n" +
                "                <input type='text' name='name' placeholder='Name (für öffentliche Liste)'>\n" +
                "                <input type='email' name='email' placeholder='E-Mail (bleibt privat)' required>\n" +
                "                <button type='submit'>Join</button>\n" +
                "            </form>\n" +
                "        </div>\n" +
                "\n" +
                "        <div class='public-list'>\n" +
                "            <strong>Live Warteliste:</strong>\n" +
                "            <ul>" + userListHtml.toString() + "</ul>\n" +
                "        </div>\n" +
                "\n" +
                "        <div class='footer'>\n" +
                "            Bugs: marcelrester@gmail.com | Entwickelt als Programmier-Übung \"http-server\"\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
            
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, bytes.length);
            t.getResponseBody().write(bytes);
            t.getResponseBody().close();
        }
    }

    static class JoinHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equalsIgnoreCase(t.getRequestMethod())) {
                Scanner s = new Scanner(t.getRequestBody()).useDelimiter("\\A");
                String body = s.hasNext() ? s.next() : "";
                
                // Simples Parsing: name=XYZ&email=XYZ
                String name = "Anonym";
                try {
                    String[] parts = body.split("&");
                    name = parts[0].split("=")[1].replace("+", " ");
                    if (name.isEmpty()) name = "Anonym";
                } catch (Exception e) { /* fallback anonym */ }

                publicWaitlist.add(0, name + " (Joined 🚀)"); // Neuen User oben hinzufügen

                t.getResponseHeaders().set("Location", "/");
                t.sendResponseHeaders(303, -1);
                t.getResponseBody().close();
            }
        }
    }

    static class ImageHandler implements HttpHandler {
	private String file;
        public ImageHandler(String p) {
            this.file = p;
        }
        @Override
        public void handle(HttpExchange t) throws IOException {
            File file = new File(this.file);
            if (file.exists()) {
                t.getResponseHeaders().set("Content-Type", "image/png");
                t.sendResponseHeaders(200, file.length());
                Files.copy(file.toPath(), t.getResponseBody());
            } else { t.sendResponseHeaders(404, 0); }
            t.getResponseBody().close();
        }
    }
}
