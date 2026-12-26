package antifraud.repository;

import antifraud.entity.Transaction;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface TransactionRepository extends CrudRepository<Transaction, Long> {
    List<Transaction> findByNumberAndDateBetween(String number, LocalDateTime from, LocalDateTime to);
    List<Transaction> findAllByOrderByIdAsc();
    List<Transaction> findByNumberOrderByIdAsc(String number);

    @Query(value = """
        SELECT DISTINCT r.code
        FROM world_region r
        JOIN transaction t ON r.id = t.region_id
        WHERE t.date BETWEEN DATEADD('HOUR', -1, CAST(:date AS TIMESTAMP)) AND :date
        AND t.region_id <> :regionId
        AND t.number = :number
        """, nativeQuery = true)
    Set<String> findAllRegionsOfPreviousHourByNumberAndDiffRegion(@Param("number") String number, @Param("regionId") long regionId, @Param("date")LocalDateTime date);


    @Query(value = """
    SELECT DISTINCT t.ip FROM transaction t
    WHERE t.date BETWEEN DATEADD('HOUR', -1, CAST(:date AS TIMESTAMP)) AND :date
    AND t.ip <> :ip
    AND t.number = :number
    """, nativeQuery = true)
    Set<String> findAllIpsOfPreviousHourByNumberAndDiffIp(@Param("number") String number,@Param("ip") String ip, @Param("date") LocalDateTime date);
}
