package com.habittracker;

import com.habittracker.server.HabitServer;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            try { 
                port = Integer.parseInt(args[0]); 
            } catch (NumberFormatException ignored) {}
        }
        
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     HabitFlow - Starting...             ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("Working directory: " + System.getProperty("user.dir"));
        
        HabitServer server = new HabitServer(port);
        server.start();
    }
}