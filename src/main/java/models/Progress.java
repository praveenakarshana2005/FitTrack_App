package models;

import lombok.*;

import java.time.LocalDate;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Progress {
    private int id;
    private double weight;
    private double bodyFat; // percentage
    private LocalDate date;
    private int userId;
}
