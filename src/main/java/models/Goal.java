package models;

import lombok.*;

import java.time.LocalDate;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Goal {
    private int id;
    private String description;
    private LocalDate targetDate;
    private boolean achieved;
    private int userId;
}
