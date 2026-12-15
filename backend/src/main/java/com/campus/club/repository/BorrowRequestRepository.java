package com.campus.club.repository;

import com.campus.club.entity.BorrowRequest;
import com.campus.club.entity.BorrowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {

    Page<BorrowRequest> findByApplicantIdOrderByCreatedAtDesc(Long applicantId, Pageable pageable);

    Page<BorrowRequest> findByApplicantIdAndStatusOrderByCreatedAtDesc(
            Long applicantId, BorrowStatus status, Pageable pageable);

    @Query("""
            select r from BorrowRequest r
            where (:status is null or r.status = :status)
              and (:keyword = ''
                   or lower(r.equipment.name) like lower(concat('%', :keyword, '%'))
                   or lower(r.applicant.realName) like lower(concat('%', :keyword, '%'))
                   or lower(r.applicant.username) like lower(concat('%', :keyword, '%')))
            order by r.createdAt desc
            """)
    Page<BorrowRequest> searchAll(@Param("status") BorrowStatus status,
                                  @Param("keyword") String keyword,
                                  Pageable pageable);

    long countByStatus(BorrowStatus status);

    long countByApplicantIdAndStatus(Long applicantId, BorrowStatus status);

    @Query("""
            select count(r) from BorrowRequest r
            where r.status = :borrowed and r.dueDate < :today
            """)
    long countOverdue(@Param("borrowed") BorrowStatus borrowed, @Param("today") LocalDate today);

    boolean existsByApplicantIdAndEquipmentIdAndStatusIn(
            Long applicantId, Long equipmentId, Collection<BorrowStatus> statuses);

    boolean existsByEquipmentId(Long equipmentId);

    boolean existsByEquipmentIdAndStatusIn(Long equipmentId, Collection<BorrowStatus> statuses);

    @Query("select r.status, count(r) from BorrowRequest r group by r.status")
    List<Object[]> countGroupByStatus();

    @Query("""
            select year(r.createdAt), month(r.createdAt), count(r)
            from BorrowRequest r
            where r.createdAt >= :start
            group by year(r.createdAt), month(r.createdAt)
            order by year(r.createdAt), month(r.createdAt)
            """)
    List<Object[]> countGroupByMonth(@Param("start") LocalDateTime start);

    @Query("""
            select r.equipment.name, sum(r.quantity)
            from BorrowRequest r
            group by r.equipment.id, r.equipment.name
            order by sum(r.quantity) desc
            """)
    List<Object[]> topEquipment(Pageable pageable);
}
