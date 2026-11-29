package com.sakatsu.notes.visit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    @Query("""
            select v from Visit v join fetch v.sauna
            order by v.visitedOn desc, v.id desc
            """)
    List<Visit> findAllWithSauna();

    @Query("""
            select v from Visit v join fetch v.sauna s
            where s.id = :saunaId
            order by v.visitedOn desc, v.id desc
            """)
    List<Visit> findBySaunaIdWithSauna(@Param("saunaId") Long saunaId);

    @Query("select v from Visit v join fetch v.sauna where v.id = :id")
    Optional<Visit> findByIdWithSauna(@Param("id") Long id);

    @Query("""
            select new com.sakatsu.notes.visit.VisitStats(v.sauna.id, count(v), avg(v.overall), max(v.visitedOn))
            from Visit v group by v.sauna.id
            """)
    List<VisitStats> statsBySauna();

    @Query("""
            select new com.sakatsu.notes.visit.VisitStats(v.sauna.id, count(v), avg(v.overall), max(v.visitedOn))
            from Visit v where v.sauna.id = :saunaId group by v.sauna.id
            """)
    Optional<VisitStats> statsForSauna(@Param("saunaId") Long saunaId);
}
