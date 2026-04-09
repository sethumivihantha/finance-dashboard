package financedashboard.repository;
import financedashboard.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findTop10ByUserIdOrderByTxDateDesc(Long userId);

    @Query("SELECT t FROM Transaction t WHERE t.userId = :uid AND MONTH(t.txDate) = :month AND YEAR(t.txDate) = :year")
    List<Transaction> findByUserIdAndMonthAndYear(@Param("uid") Long uid, @Param("month") int month, @Param("year") int year);
}