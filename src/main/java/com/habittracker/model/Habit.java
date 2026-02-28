package com.habittracker.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Habit {
    private String id;
    private String name;
    private String description;
    private String category;
    private String icon;
    private String color;
    private int targetDays;
    private List<String> completedDates;
    private LocalDate createdDate;
    private int totalPoints;

    public Habit() {
        this.id = UUID.randomUUID().toString();
        this.completedDates = new ArrayList<>();
        this.createdDate = LocalDate.now();
        this.totalPoints = 0;
        this.targetDays = 7;
        this.icon = "📝";
        this.color = "#7c6bff";
        this.category = "health";
    }

    public Habit(String name, String description, String category, String icon, String color, int targetDays) {
        this();
        this.name = name;
        this.description = description;
        this.category = category;
        this.icon = icon;
        this.color = color;
        this.targetDays = targetDays;
    }

    public int getCurrentStreak() {
        if (completedDates.isEmpty()) return 0;
        
        List<LocalDate> dates = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (String d : completedDates) {
            dates.add(LocalDate.parse(d, fmt));
        }
        Collections.sort(dates, Collections.reverseOrder());
        
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        
        if (!dates.get(0).equals(today) && !dates.get(0).equals(yesterday)) return 0;
        
        int streak = 1;
        for (int i = 1; i < dates.size(); i++) {
            if (dates.get(i).equals(dates.get(i-1).minusDays(1))) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    public int getLongestStreak() {
        if (completedDates.isEmpty()) return 0;
        
        List<LocalDate> dates = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (String d : completedDates) {
            dates.add(LocalDate.parse(d, fmt));
        }
        Collections.sort(dates);
        
        int longest = 1, current = 1;
        for (int i = 1; i < dates.size(); i++) {
            if (dates.get(i).equals(dates.get(i-1).plusDays(1))) {
                current++;
                longest = Math.max(longest, current);
            } else {
                current = 1;
            }
        }
        return longest;
    }

    public boolean isCompletedToday() {
        return completedDates.contains(LocalDate.now().toString());
    }

    public double getCompletionRate() {
        if (completedDates.isEmpty()) return 0;
        LocalDate start = createdDate;
        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(start, LocalDate.now()) + 1;
        return Math.min(100.0, (completedDates.size() * 100.0) / totalDays);
    }

    public int getWeeklyCompletions() {
        LocalDate weekAgo = LocalDate.now().minusDays(6);
        int count = 0;
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (String d : completedDates) {
            LocalDate date = LocalDate.parse(d, fmt);
            if (!date.isBefore(weekAgo) && !date.isAfter(LocalDate.now())) count++;
        }
        return count;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public int getTargetDays() { return targetDays; }
    public void setTargetDays(int targetDays) { this.targetDays = targetDays; }
    public List<String> getCompletedDates() { return completedDates; }
    public void setCompletedDates(List<String> completedDates) { this.completedDates = completedDates; }
    public String getCreatedDate() { return createdDate.toString(); }
    public void setCreatedDate(String createdDate) { this.createdDate = LocalDate.parse(createdDate); }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
}