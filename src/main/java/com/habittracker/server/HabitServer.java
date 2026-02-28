package com.habittracker.server;

import com.habittracker.model.Habit;
import com.habittracker.service.HabitService;
import com.habittracker.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class HabitServer {
    private final HabitService habitService;
    private final int port;

    public HabitServer(int port) {
        this.port = port;
        this.habitService = new HabitService();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Create contexts
        server.createContext("/", new StaticHandler());
        server.createContext("/api/habits", new HabitsHandler());
        server.createContext("/api/habits/toggle", new ToggleHandler());
        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/api/insights", new InsightsHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Habit Tracker Server Started! 🚀        ║");
        System.out.println("║   Open: http://localhost:" + port + "              ║");
        System.out.println("║   Data saved to: habit_data.json          ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Accept");
        exchange.getResponseHeaders().set("Access-Control-Max-Age", "3600");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendError(HttpExchange exchange, int code, String message) throws IOException {
        sendResponse(exchange, code, "{\"error\":\"" + message + "\"}");
    }

    private String readBody(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();
        isr.close();
        return sb.toString();
    }

    // ==================== STATIC HANDLER ====================
    class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            System.out.println("Serving static file: " + path);
            
            // Serve HTML pages
            if (path.equals("/") || path.equals("/index.html")) {
                serveFile("index.html", "text/html", exchange);
            } else if (path.equals("/habits.html")) {
                serveFile("habits.html", "text/html", exchange);
            } else if (path.equals("/analytics.html")) {
                serveFile("analytics.html", "text/html", exchange);
            } else if (path.equals("/achievements.html")) {
                serveFile("achievements.html", "text/html", exchange);
            } else if (path.equals("/profile.html")) {
                serveFile("profile.html", "text/html", exchange);
            } 
            // Serve CSS files
            else if (path.startsWith("/css/")) {
                String filename = path.substring(1); // Remove leading /
                serveFile(filename, "text/css", exchange);
            }
            // Serve JS files
            else if (path.startsWith("/js/")) {
                String filename = path.substring(1); // Remove leading /
                serveFile(filename, "application/javascript", exchange);
            }
            else {
                sendError(exchange, 404, "File not found: " + path);
            }
        }
        
        private void serveFile(String filename, String contentType, HttpExchange exchange) throws IOException {
            // Try to get from classpath first
            InputStream is = getClass().getClassLoader().getResourceAsStream("static/" + filename);
            
            // If not found, try file system
            if (is == null) {
                File f = new File("src/main/resources/static/" + filename);
                if (f.exists()) {
                    is = new FileInputStream(f);
                }
            }
            
            // Try target/classes as last resort
            if (is == null) {
                File f = new File("target/classes/static/" + filename);
                if (f.exists()) {
                    is = new FileInputStream(f);
                }
            }
            
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
                is.close();
                System.out.println("✅ Served: " + filename);
            } else {
                System.out.println("❌ File not found: " + filename);
                String error = "<html><body><h1>404 - " + filename + " Not Found</h1>" +
                              "<p>Looking in:</p>" +
                              "<ul>" +
                              "<li>src/main/resources/static/" + filename + "</li>" +
                              "<li>target/classes/static/" + filename + "</li>" +
                              "</ul></body></html>";
                byte[] bytes = error.getBytes();
                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(404, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
        }
    }

    // ==================== API HANDLERS ====================
    class HabitsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Handle CORS preflight
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{}");
                return;
            }

            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");

            try {
                if ("GET".equals(method)) {
                    // Get all habits
                    List<Habit> habits = habitService.getAllHabits();
                    String json = JsonUtil.toJson(habits);
                    System.out.println("GET /api/habits - Returning " + habits.size() + " habits");
                    sendResponse(exchange, 200, json);
                    
                } else if ("POST".equals(method)) {
                    // Create new habit
                    String body = readBody(exchange);
                    System.out.println("POST /api/habits - Received: " + body);
                    
                    if (body == null || body.isEmpty()) {
                        sendError(exchange, 400, "Empty request body");
                        return;
                    }
                    
                    Map<String, Object> map = JsonUtil.parseObject(body);
                    Habit habit = JsonUtil.mapToHabit(map);
                    
                    habit = habitService.addHabit(habit);
                    System.out.println("Created habit: " + habit.getName() + " with ID: " + habit.getId());
                    
                    sendResponse(exchange, 201, JsonUtil.toJson(habit));
                    
                } else if ("PUT".equals(method) && parts.length >= 4) {
                    String id = parts[3];
                    String body = readBody(exchange);
                    Map<String, Object> map = JsonUtil.parseObject(body);
                    map.put("id", id);
                    Habit habit = JsonUtil.mapToHabit(map);
                    habit = habitService.updateHabit(habit);
                    
                    if (habit != null) {
                        sendResponse(exchange, 200, JsonUtil.toJson(habit));
                    } else {
                        sendError(exchange, 404, "Habit not found");
                    }
                    
                } else if ("DELETE".equals(method) && parts.length >= 4) {
                    String id = parts[3];
                    boolean deleted = habitService.deleteHabit(id);
                    
                    if (deleted) {
                        sendResponse(exchange, 200, "{\"deleted\":true}");
                    } else {
                        sendError(exchange, 404, "Habit not found");
                    }
                    
                } else {
                    sendError(exchange, 405, "Method not allowed");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange, 500, e.getMessage());
            }
        }
    }

    class ToggleHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{}");
                return;
            }

            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            
            String id = path.replace("/api/habits/toggle/", "");
            if (id.contains("/")) {
                id = id.substring(0, id.indexOf("/"));
            }
            
            System.out.println("POST /api/habits/toggle/" + id);

            if ("POST".equals(method)) {
                Map<String, Object> result = habitService.toggleHabitCompletion(id);
                
                if (result == null) {
                    sendError(exchange, 404, "Habit not found");
                } else {
                    sendResponse(exchange, 200, JsonUtil.toJson(result));
                }
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        }
    }

    class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{}");
                return;
            }
            
            if ("GET".equals(exchange.getRequestMethod())) {
                Map<String, Object> stats = habitService.getStats();
                sendResponse(exchange, 200, JsonUtil.toJson(stats));
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        }
    }

    class InsightsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{}");
                return;
            }
            
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Map<String, Object>> insights = habitService.getInsights();
                sendResponse(exchange, 200, JsonUtil.toJson(insights));
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        }
    }
}