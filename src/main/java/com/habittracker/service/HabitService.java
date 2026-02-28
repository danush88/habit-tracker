package com.habittracker.service;

import com.habittracker.model.Habit;
import com.habittracker.model.UserProfile;
import com.habittracker.util.JsonUtil;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HabitService {
    private static final String DATA_FILE = "habit_data.json";
    private List<Habit> habits;
    private UserProfile userProfile;

    public HabitService() {
        this.habits = new ArrayList<>();
        loadData();
    }

    public List<Habit> getAllHabits() {
        return habits;
    }

    public Habit getHabitById(String id) {
        return habits.stream()
                .filter(h -> h.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Habit addHabit(Habit habit) {
        if (habit.getId() == null || habit.getId().isEmpty()) {
            habit.setId(UUID.randomUUID().toString());
        }
        habits.add(habit);
        saveData();
        System.out.println("Added habit: " + habit.getName() + " - Total habits: " + habits.size());
        return habit;
    }

    public Habit updateHabit(Habit updated) {
        for (int i = 0; i < habits.size(); i++) {
            if (habits.get(i).getId().equals(updated.getId())) {
                habits.set(i, updated);
                saveData();
                return updated;
            }
        }
        return null;
    }

    public boolean deleteHabit(String id) {
        boolean removed = habits.removeIf(h -> h.getId().equals(id));
        if (removed) {
            saveData();
        }
        return removed;
    }

    public Map<String, Object> toggleHabitCompletion(String id) {
        Habit habit = getHabitById(id);
        if (habit == null) {
            System.out.println("Habit not found with ID: " + id);
            return null;
        }

        String today = LocalDate.now().toString();
        Map<String, Object> result = new HashMap<>();

        if (habit.isCompletedToday()) {
            habit.getCompletedDates().remove(today);
            result.put("completed", false);
            result.put("pointsEarned", 0);
            System.out.println("Unmarked habit: " + habit.getName());
        } else {
            habit.getCompletedDates().add(today);
            int points = calculatePoints(habit);
            userProfile.addPoints(points);
            userProfile.addStreakBadge(habit.getCurrentStreak());
            
            result.put("completed", true);
            result.put("pointsEarned", points);
            System.out.println("Marked habit complete: " + habit.getName() + " +" + points + " points");
        }

        saveData();
        
        result.put("habit", habit);
        result.put("user", userProfile);
        return result;
    }

    private int calculatePoints(Habit habit) {
        int base = 10;
        int streak = habit.getCurrentStreak();
        int bonus = 0;
        
        if (streak >= 100) bonus = 30;
        else if (streak >= 30) bonus = 15;
        else if (streak >= 7) bonus = 5;
        
        return base + bonus;
    }

    public List<Map<String, Object>> getInsights() {
        List<Map<String, Object>> insights = new ArrayList<>();

        if (habits.isEmpty()) {
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", "motivational");
            insight.put("icon", "🚀");
            insight.put("title", "Start Your Journey");
            insight.put("message", "Add your first habit and start building a better version of yourself!");
            insights.add(insight);
            return insights;
        }

        // Best performing habit
        habits.stream()
            .max(Comparator.comparingDouble(Habit::getCompletionRate))
            .ifPresent(h -> {
                Map<String, Object> insight = new HashMap<>();
                insight.put("type", "success");
                insight.put("icon", "🏆");
                insight.put("title", "Top Performer");
                insight.put("message", "\"" + h.getName() + "\" is your strongest habit with " + 
                    String.format("%.0f", h.getCompletionRate()) + "% completion rate. Keep it up!");
                insights.add(insight);
            });

        // Streak alert
        habits.stream()
            .filter(h -> h.getCurrentStreak() >= 7)
            .max(Comparator.comparingInt(Habit::getCurrentStreak))
            .ifPresent(h -> {
                Map<String, Object> insight = new HashMap<>();
                insight.put("type", "streak");
                insight.put("icon", "🔥");
                insight.put("title", "Streak Alert");
                insight.put("message", "Amazing! You have a " + h.getCurrentStreak() + "-day streak on \"" + 
                    h.getName() + "\". Don't break it today!");
                insights.add(insight);
            });

        // Struggling habit
        habits.stream()
            .filter(h -> h.getCompletionRate() < 40 && !h.getCompletedDates().isEmpty())
            .min(Comparator.comparingDouble(Habit::getCompletionRate))
            .ifPresent(h -> {
                Map<String, Object> insight = new HashMap<>();
                insight.put("type", "warning");
                insight.put("icon", "💡");
                insight.put("title", "Needs Attention");
                insight.put("message", "\"" + h.getName() + "\" has a low completion rate. Try pairing it with an existing habit.");
                insights.add(insight);
            });

        // Today's progress
        long completedToday = habits.stream().filter(Habit::isCompletedToday).count();
        if (completedToday > 0) {
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", "daily");
            insight.put("icon", "✅");
            insight.put("title", "Today's Progress");
            insight.put("message", "You've completed " + completedToday + " out of " + habits.size() + 
                " habits today. " + (completedToday == habits.size() ? "Perfect day! 🎉" : "Keep going!"));
            insights.add(insight);
        }

        return insights;
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalHabits", habits.size());
        stats.put("completedToday", habits.stream().filter(Habit::isCompletedToday).count());
        stats.put("totalCompletions", habits.stream().mapToInt(h -> h.getCompletedDates().size()).sum());
        stats.put("bestStreak", habits.stream().mapToInt(Habit::getLongestStreak).max().orElse(0));
        
        double avgCompletion = habits.stream()
            .mapToDouble(Habit::getCompletionRate)
            .average()
            .orElse(0);
        stats.put("avgCompletion", Math.round(avgCompletion * 10.0) / 10.0);
        
        stats.put("user", userProfile);
        return stats;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File file = new File(DATA_FILE);
        
        if (file.exists()) {
            try {
                String json = new String(Files.readAllBytes(file.toPath()));
                System.out.println("Loading data from: " + file.getAbsolutePath());
                
                Map<String, Object> data = JsonUtil.parseObject(json);
                
                List<Map<String, Object>> habitList = (List<Map<String, Object>>) data.get("habits");
                if (habitList != null) {
                    habits = new ArrayList<>();
                    for (Map<String, Object> hMap : habitList) {
                        Habit habit = JsonUtil.mapToHabit(hMap);
                        habits.add(habit);
                    }
                    System.out.println("Loaded " + habits.size() + " habits from file");
                }
                
                Map<String, Object> userMap = (Map<String, Object>) data.get("user");
                if (userMap != null) {
                    userProfile = JsonUtil.mapToUser(userMap);
                } else {
                    userProfile = new UserProfile("HabitHero");
                }
                
            } catch (Exception e) {
                System.err.println("Error loading data: " + e.getMessage());
                habits = new ArrayList<>();
                userProfile = new UserProfile("HabitHero");
                addSampleHabits();
            }
        } else {
            System.out.println("No data file found, creating sample data");
            habits = new ArrayList<>();
            userProfile = new UserProfile("HabitHero");
            addSampleHabits();
        }
    }

    private void addSampleHabits() {
        Habit h1 = new Habit("Morning Meditation", "10 minutes of mindful breathing", "mindfulness", "🧘", "#6C63FF", 7);
        h1.getCompletedDates().add(LocalDate.now().toString());
        h1.getCompletedDates().add(LocalDate.now().minusDays(1).toString());
        h1.getCompletedDates().add(LocalDate.now().minusDays(2).toString());
        habits.add(h1);

        Habit h2 = new Habit("Daily Exercise", "30 minutes workout", "fitness", "💪", "#FF6B6B", 5);
        h2.getCompletedDates().add(LocalDate.now().toString());
        h2.getCompletedDates().add(LocalDate.now().minusDays(1).toString());
        habits.add(h2);

        Habit h3 = new Habit("Read Books", "Read for 20 minutes", "learning", "📚", "#4ECDC4", 7);
        h3.getCompletedDates().add(LocalDate.now().minusDays(1).toString());
        habits.add(h3);

        System.out.println("Added " + habits.size() + " sample habits");
        saveData();
    }

    private void saveData() {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("habits", habits);
            data.put("user", userProfile);
            
            String json = JsonUtil.toJson(data);
            Files.write(Paths.get(DATA_FILE), json.getBytes());
            System.out.println("Data saved to: " + new File(DATA_FILE).getAbsolutePath());
            System.out.println("Saved " + habits.size() + " habits");
            
        } catch (Exception e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }
}