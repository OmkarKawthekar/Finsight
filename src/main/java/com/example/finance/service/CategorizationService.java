package com.example.finance.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class CategorizationService {
    
    private final Map<String, List<String>> categoryKeywords = new HashMap<>();
    private final Map<String, String> merchantCategoryMap = new HashMap<>();
    
    public CategorizationService() {
        initializeCategoryKeywords();
        initializeMerchantCategories();
    }
    
    public CategorizationResult categorize(String description, String merchantName) {
        String normalizedDescription = normalizeText(description);
        String normalizedMerchant = normalizeText(merchantName);
        
        // First check merchant-specific categorization
        String merchantCategory = merchantCategoryMap.get(normalizedMerchant);
        if (merchantCategory != null) {
            return new CategorizationResult(merchantCategory, "HIGH", getSubCategory(merchantCategory, normalizedDescription));
        }
        
        // Then check keyword-based categorization
        String category = categorizeByKeywords(normalizedDescription);
        String confidence = calculateConfidence(normalizedDescription, category);
        String subCategory = getSubCategory(category, normalizedDescription);
        
        return new CategorizationResult(category, confidence, subCategory);
    }
    
    public String categorize(String description) {
        return categorize(description, "").getCategory();
    }
    
    private String categorizeByKeywords(String text) {
        Map<String, Integer> categoryScores = new HashMap<>();
        
        for (Map.Entry<String, List<String>> entry : categoryKeywords.entrySet()) {
            String category = entry.getKey();
            List<String> keywords = entry.getValue();
            
            int score = 0;
            for (String keyword : keywords) {
                if (text.contains(keyword.toLowerCase())) {
                    score++;
                }
            }
            categoryScores.put(category, score);
        }
        
        // Find category with highest score
        return categoryScores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Other");
    }
    
    private String calculateConfidence(String text, String category) {
        List<String> keywords = categoryKeywords.get(category);
        if (keywords == null) return "LOW";
        
        int matches = 0;
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase())) {
                matches++;
            }
        }
        
        double ratio = (double) matches / keywords.size();
        if (ratio >= 0.5) return "HIGH";
        if (ratio >= 0.2) return "MEDIUM";
        return "LOW";
    }
    
    private String getSubCategory(String category, String text) {
        switch (category) {
            case "FOOD_AND_DRINK":
                if (text.contains("restaurant") || text.contains("cafe") || text.contains("dining")) return "Restaurants";
                if (text.contains("grocery") || text.contains("supermarket")) return "Groceries";
                if (text.contains("coffee") || text.contains("starbucks")) return "Coffee";
                return "Dining Out";
                
            case "TRANSPORTATION":
                if (text.contains("uber") || text.contains("lyft") || text.contains("taxi")) return "Ride Sharing";
                if (text.contains("gas") || text.contains("fuel") || text.contains("petrol")) return "Fuel";
                if (text.contains("parking")) return "Parking";
                if (text.contains("public") || text.contains("bus") || text.contains("train")) return "Public Transit";
                return "Other Transport";
                
            case "SHOPPING":
                if (text.contains("amazon") || text.contains("online")) return "Online Shopping";
                if (text.contains("clothing") || text.contains("apparel")) return "Clothing";
                if (text.contains("electronics")) return "Electronics";
                if (text.contains("home") || text.contains("furniture")) return "Home & Garden";
                return "General Shopping";
                
            case "ENTERTAINMENT":
                if (text.contains("movie") || text.contains("cinema") || text.contains("theater")) return "Movies";
                if (text.contains("netflix") || text.contains("spotify")) return "Streaming";
                if (text.contains("game") || text.contains("gaming")) return "Gaming";
                if (text.contains("concert") || text.contains("show")) return "Events";
                return "Entertainment";
                
            case "HEALTH_AND_FITNESS":
                if (text.contains("doctor") || text.contains("medical")) return "Medical";
                if (text.contains("pharmacy") || text.contains("drug")) return "Pharmacy";
                if (text.contains("dental")) return "Dental";
                if (text.contains("gym") || text.contains("fitness")) return "Fitness";
                return "Healthcare";
                
            case "UTILITIES":
                if (text.contains("electric") || text.contains("power")) return "Electricity";
                if (text.contains("water")) return "Water";
                if (text.contains("gas") || text.contains("heating")) return "Gas";
                if (text.contains("internet") || text.contains("wifi")) return "Internet";
                return "Utilities";
                
            case "INCOME":
                if (text.contains("salary") || text.contains("wage")) return "Salary";
                if (text.contains("bonus") || text.contains("commission")) return "Bonus";
                if (text.contains("refund") || text.contains("return")) return "Refund";
                return "Income";
                
            default:
                return "General";
        }
    }
    
    private String normalizeText(String text) {
        if (text == null) return "";
        return text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").trim();
    }
    
    private void initializeCategoryKeywords() {
        categoryKeywords.put("FOOD_AND_DRINK", Arrays.asList(
            "restaurant", "cafe", "dining", "food", "meal", "lunch", "dinner", "breakfast",
            "grocery", "supermarket", "market", "coffee", "pizza", "burger", "sushi",
            "mcdonald", "kfc", "subway", "domino", "starbucks", "dunkin"
        ));
        
        categoryKeywords.put("TRANSPORTATION", Arrays.asList(
            "uber", "lyft", "taxi", "transport", "gas", "fuel", "petrol", "parking",
            "bus", "train", "metro", "subway", "public", "car", "auto", "vehicle",
            "maintenance", "repair", "insurance", "toll", "fare"
        ));
        
        categoryKeywords.put("SHOPPING", Arrays.asList(
            "amazon", "ebay", "walmart", "target", "costco", "shop", "store", "mall",
            "clothing", "apparel", "shirt", "pants", "shoes", "electronics", "phone",
            "laptop", "computer", "home", "furniture", "decor", "beauty", "cosmetics"
        ));
        
        categoryKeywords.put("ENTERTAINMENT", Arrays.asList(
            "movie", "cinema", "theater", "netflix", "spotify", "game", "gaming",
            "concert", "show", "event", "ticket", "sport", "gym", "fitness", "yoga",
            "amusement", "park", "museum", "zoo", "aquarium"
        ));
        
        categoryKeywords.put("HEALTH_AND_FITNESS", Arrays.asList(
            "doctor", "medical", "hospital", "clinic", "pharmacy", "drug", "medicine",
            "dental", "dentist", "vision", "optical", "therapy", "treatment", "insurance",
            "gym", "fitness", "yoga", "sport", "health"
        ));
        
        categoryKeywords.put("UTILITIES", Arrays.asList(
            "electric", "power", "water", "gas", "heating", "internet", "wifi", "phone",
            "cable", "tv", "utility", "bill", "service"
        ));
        
        categoryKeywords.put("OTHER", Arrays.asList(
            "rent", "mortgage", "home", "house", "apartment", "condo", "property",
            "maintenance", "repair", "insurance", "hoa", "association"
        ));
        
        categoryKeywords.put("INCOME", Arrays.asList(
            "salary", "wage", "payroll", "bonus", "commission", "refund", "return",
            "deposit", "transfer", "credit"
        ));
    }
    
    private void initializeMerchantCategories() {
        // Major merchants with known categories
        merchantCategoryMap.put("uber", "TRANSPORTATION");
        merchantCategoryMap.put("lyft", "TRANSPORTATION");
        merchantCategoryMap.put("amazon", "SHOPPING");
        merchantCategoryMap.put("walmart", "SHOPPING");
        merchantCategoryMap.put("target", "SHOPPING");
        merchantCategoryMap.put("starbucks", "FOOD_AND_DRINK");
        merchantCategoryMap.put("mcdonald", "FOOD_AND_DRINK");
        merchantCategoryMap.put("netflix", "ENTERTAINMENT");
        merchantCategoryMap.put("spotify", "ENTERTAINMENT");
        merchantCategoryMap.put("apple", "SHOPPING");
        merchantCategoryMap.put("google", "UTILITIES");
        merchantCategoryMap.put("microsoft", "SHOPPING");
    }
    
    public static class CategorizationResult {
        private final String category;
        private final String confidence;
        private final String subCategory;
        
        public CategorizationResult(String category, String confidence, String subCategory) {
            this.category = category;
            this.confidence = confidence;
            this.subCategory = subCategory;
        }
        
        public String getCategory() { return category; }
        public String getConfidence() { return confidence; }
        public String getSubCategory() { return subCategory; }
    }
}
