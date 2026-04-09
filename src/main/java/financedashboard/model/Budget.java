package financedashboard.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category;

    @Column(name = "budget_limit")
    private BigDecimal budgetLimit;

    @Column(name = "month_year")
    private String monthYear;

    @Column(name = "user_id")
    private Long userId;
}