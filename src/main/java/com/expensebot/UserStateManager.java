package com.expensebot;

import java.util.HashMap;
import java.util.Map;

public class UserStateManager {

    private Map<Long, UserState> userStates = new HashMap<>();
    private Map<Long, String> pendingCategories = new HashMap<>();
    private Map<Long, Double> pendingAmounts = new HashMap<>();

    public UserState getUserState(Long userId){
        return userStates.getOrDefault(userId, UserState.DEFAULT);
    }

    public void setUserState(Long userId, UserState state){
        userStates.put(userId, state);
    }

    public void setPendingCategory(Long userId, String category){
        pendingCategories.put(userId, category);
    }

    public String getPendingCategory(Long userId){
        return pendingCategories.get(userId);
    }

    public void setPendingAmount(Long userId, Double amount){
        pendingAmounts.put(userId, amount);
    }

    public Double getPendingAmount(Long userId){
        return pendingAmounts.get(userId);
    }

    public void clearUserStates(Long userId){
        userStates.remove(userId);
        pendingCategories.remove(userId);
        pendingAmounts.remove(userId);
    }


}
