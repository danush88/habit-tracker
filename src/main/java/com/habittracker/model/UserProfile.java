package com.habittracker.model;

import java.util.ArrayList;
import java.util.List;

public class UserProfile {
    private String username;
    private int totalPoints;
    private int level;
    private List<String> badges;
    private int currentXP;
    private int xpToNextLevel;

    public UserProfile(String username) {
        this.username = username;
        this.totalPoints = 0;
        this.level = 1;
        this.badges = new ArrayList<>();
        this.currentXP = 0;
        this.xpToNextLevel = 100;
    }

    public void addPoints(int points) {
        this.totalPoints += points;
        this.currentXP += points;
        checkLevelUp();
        checkBadges();
    }

    private void checkLevelUp() {
        while (currentXP >= xpToNextLevel) {
            currentXP -= xpToNextLevel;
            level++;
            xpToNextLevel = level * 100;
        }
    }

    private void checkBadges() {
        if (totalPoints >= 100 && !badges.contains("CENTURY")) badges.add("CENTURY");
        if (totalPoints >= 500 && !badges.contains("HIGH_FIVE")) badges.add("HIGH_FIVE");
        if (totalPoints >= 1000 && !badges.contains("GRAND")) badges.add("GRAND");
        if (level >= 5 && !badges.contains("LEVEL_5")) badges.add("LEVEL_5");
        if (level >= 10 && !badges.contains("LEVEL_10")) badges.add("LEVEL_10");
    }

    public void addStreakBadge(int streak) {
        if (streak >= 7 && !badges.contains("WEEK_WARRIOR")) badges.add("WEEK_WARRIOR");
        if (streak >= 30 && !badges.contains("MONTHLY_MASTER")) badges.add("MONTHLY_MASTER");
        if (streak >= 100 && !badges.contains("CENTURY_STREAK")) badges.add("CENTURY_STREAK");
    }

    // Getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public List<String> getBadges() { return badges; }
    public void setBadges(List<String> badges) { this.badges = badges; }
    public int getCurrentXP() { return currentXP; }
    public void setCurrentXP(int currentXP) { this.currentXP = currentXP; }
    public int getXpToNextLevel() { return xpToNextLevel; }
    public void setXpToNextLevel(int xpToNextLevel) { this.xpToNextLevel = xpToNextLevel; }
}