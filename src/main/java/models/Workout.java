package models;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Workout {
    private int id;
    private String exercise;
    private String category;
    private int duration;
    private int calories;
    private LocalDate date;
    private int userId;

    public Workout(String ex, String cat, int duration, int calories, LocalDate d, int userId) {
        this.exercise = ex;
        this.category = cat;
        this.duration = duration;
        this.calories = calories;
        this.date = d;
        this.userId = userId;
    }
}
