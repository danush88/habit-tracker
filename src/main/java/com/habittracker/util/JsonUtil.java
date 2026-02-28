package com.habittracker.util;

import com.habittracker.model.Habit;
import com.habittracker.model.UserProfile;

import java.util.*;
import java.time.LocalDate;

public class JsonUtil {

    public static String toJson(Object obj) {
        if (obj == null) return "null";
        
        if (obj instanceof String) {
            return "\"" + escapeString((String) obj) + "\"";
        }
        
        if (obj instanceof Boolean || obj instanceof Number) {
            return obj.toString();
        }
        
        if (obj instanceof LocalDate) {
            return "\"" + obj.toString() + "\"";
        }
        
        if (obj instanceof List) {
            List<?> list = (List<?>) obj;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toJson(list.get(i)));
            }
            sb.append("]");
            return sb.toString();
        }
        
        if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(e.getKey()).append("\":").append(toJson(e.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
        
        if (obj instanceof Habit) {
            return habitToJson((Habit) obj);
        }
        
        if (obj instanceof UserProfile) {
            return userToJson((UserProfile) obj);
        }
        
        return "\"" + obj.toString() + "\"";
    }

    private static String habitToJson(Habit h) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", h.getId());
        map.put("name", h.getName());
        map.put("description", h.getDescription() != null ? h.getDescription() : "");
        map.put("category", h.getCategory());
        map.put("icon", h.getIcon());
        map.put("color", h.getColor());
        map.put("targetDays", h.getTargetDays());
        map.put("completedDates", h.getCompletedDates());
        map.put("createdDate", h.getCreatedDate());
        map.put("totalPoints", h.getTotalPoints());
        return toJson(map);
    }

    private static String userToJson(UserProfile u) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("username", u.getUsername());
        map.put("totalPoints", u.getTotalPoints());
        map.put("level", u.getLevel());
        map.put("badges", u.getBadges());
        map.put("currentXP", u.getCurrentXP());
        map.put("xpToNextLevel", u.getXpToNextLevel());
        return toJson(map);
    }

    private static String escapeString(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new HashMap<>();
        }
        json = json.trim();
        if (json.startsWith("{")) {
            return (Map<String, Object>) parseValue(json, new int[]{0});
        }
        return new HashMap<>();
    }

    private static Object parseValue(String json, int[] pos) {
        skipWhitespace(json, pos);
        if (pos[0] >= json.length()) return null;
        
        char c = json.charAt(pos[0]);
        if (c == '{') return parseMap(json, pos);
        if (c == '[') return parseArray(json, pos);
        if (c == '"') return parseString(json, pos);
        if (c == 't') { pos[0] += 4; return Boolean.TRUE; }
        if (c == 'f') { pos[0] += 5; return Boolean.FALSE; }
        if (c == 'n') { pos[0] += 4; return null; }
        
        return parseNumber(json, pos);
    }

    private static Map<String, Object> parseMap(String json, int[] pos) {
        Map<String, Object> map = new LinkedHashMap<>();
        pos[0]++; // skip {
        skipWhitespace(json, pos);
        
        while (pos[0] < json.length() && json.charAt(pos[0]) != '}') {
            String key = parseString(json, pos);
            skipWhitespace(json, pos);
            
            if (pos[0] < json.length() && json.charAt(pos[0]) == ':') {
                pos[0]++; // skip :
            }
            
            Object value = parseValue(json, pos);
            map.put(key, value);
            
            skipWhitespace(json, pos);
            if (pos[0] < json.length() && json.charAt(pos[0]) == ',') {
                pos[0]++; // skip ,
                skipWhitespace(json, pos);
            }
        }
        
        if (pos[0] < json.length() && json.charAt(pos[0]) == '}') {
            pos[0]++; // skip }
        }
        
        return map;
    }

    private static List<Object> parseArray(String json, int[] pos) {
        List<Object> list = new ArrayList<>();
        pos[0]++; // skip [
        skipWhitespace(json, pos);
        
        while (pos[0] < json.length() && json.charAt(pos[0]) != ']') {
            list.add(parseValue(json, pos));
            skipWhitespace(json, pos);
            
            if (pos[0] < json.length() && json.charAt(pos[0]) == ',') {
                pos[0]++; // skip ,
                skipWhitespace(json, pos);
            }
        }
        
        if (pos[0] < json.length() && json.charAt(pos[0]) == ']') {
            pos[0]++; // skip ]
        }
        
        return list;
    }

    private static String parseString(String json, int[] pos) {
        if (pos[0] >= json.length() || json.charAt(pos[0]) != '"') {
            return "";
        }
        
        pos[0]++; // skip opening "
        StringBuilder sb = new StringBuilder();
        
        while (pos[0] < json.length()) {
            char c = json.charAt(pos[0]);
            if (c == '"') {
                pos[0]++; // skip closing "
                break;
            }
            if (c == '\\') {
                pos[0]++;
                if (pos[0] < json.length()) {
                    char esc = json.charAt(pos[0]);
                    switch (esc) {
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case 'r': sb.append('\r'); break;
                        default: sb.append(esc);
                    }
                }
            } else {
                sb.append(c);
            }
            pos[0]++;
        }
        
        return sb.toString();
    }

    private static Object parseNumber(String json, int[] pos) {
        int start = pos[0];
        while (pos[0] < json.length() && "0123456789.-+eE".indexOf(json.charAt(pos[0])) >= 0) {
            pos[0]++;
        }
        String num = json.substring(start, pos[0]);
        try {
            if (num.contains(".") || num.contains("e") || num.contains("E")) {
                return Double.parseDouble(num);
            }
            long l = Long.parseLong(num);
            if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) {
                return (int) l;
            }
            return l;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void skipWhitespace(String json, int[] pos) {
        while (pos[0] < json.length() && Character.isWhitespace(json.charAt(pos[0]))) {
            pos[0]++;
        }
    }

    @SuppressWarnings("unchecked")
    public static Habit mapToHabit(Map<String, Object> map) {
        Habit h = new Habit();
        
        String id = (String) map.get("id");
        if (id != null && !id.isEmpty()) {
            h.setId(id);
        }
        
        h.setName((String) map.getOrDefault("name", "New Habit"));
        h.setDescription((String) map.getOrDefault("description", ""));
        h.setCategory((String) map.getOrDefault("category", "health"));
        h.setIcon((String) map.getOrDefault("icon", "📝"));
        h.setColor((String) map.getOrDefault("color", "#7c6bff"));
        
        Object td = map.get("targetDays");
        if (td instanceof Number) {
            h.setTargetDays(((Number) td).intValue());
        }
        
        Object dates = map.get("completedDates");
        if (dates instanceof List) {
            List<Object> dl = (List<Object>) dates;
            List<String> sl = new ArrayList<>();
            for (Object d : dl) {
                if (d != null) {
                    sl.add(d.toString());
                }
            }
            h.setCompletedDates(sl);
        }
        
        String cd = (String) map.get("createdDate");
        if (cd != null) {
            h.setCreatedDate(cd);
        }
        
        Object tp = map.get("totalPoints");
        if (tp instanceof Number) {
            h.setTotalPoints(((Number) tp).intValue());
        }
        
        return h;
    }

    @SuppressWarnings("unchecked")
    public static UserProfile mapToUser(Map<String, Object> map) {
        String username = (String) map.getOrDefault("username", "HabitHero");
        UserProfile u = new UserProfile(username);
        
        Object tp = map.get("totalPoints");
        if (tp instanceof Number) {
            u.setTotalPoints(((Number) tp).intValue());
        }
        
        Object lv = map.get("level");
        if (lv instanceof Number) {
            u.setLevel(((Number) lv).intValue());
        }
        
        Object xp = map.get("currentXP");
        if (xp instanceof Number) {
            u.setCurrentXP(((Number) xp).intValue());
        }
        
        Object nxp = map.get("xpToNextLevel");
        if (nxp instanceof Number) {
            u.setXpToNextLevel(((Number) nxp).intValue());
        }
        
        Object badges = map.get("badges");
        if (badges instanceof List) {
            List<Object> bl = (List<Object>) badges;
            List<String> sl = new ArrayList<>();
            for (Object b : bl) {
                if (b != null) {
                    sl.add(b.toString());
                }
            }
            u.setBadges(sl);
        }
        
        return u;
    }
}