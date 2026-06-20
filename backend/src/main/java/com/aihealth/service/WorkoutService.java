package com.aihealth.service;

import com.aihealth.entity.Workout;
import java.util.List;

public interface WorkoutService {
    List<Workout> getWorkoutsByUsernameAndMonth(String username, int year, int month);
    List<Workout> getWorkoutsByUsername(String username);
    List<Workout> getWorkoutsByUsernameAndDateRange(String username, String startDate, String endDate);
    Workout addWorkout(Workout workout);
    Workout addWorkout(Workout workout, boolean enableAi);
    Workout updateWorkout(Workout workout);
    Workout updateWorkout(Workout workout, boolean enableAi);
    void deleteWorkout(Long id);
    void batchDeleteWorkouts(List<Long> ids);
    Workout getWorkoutById(Long id);
}