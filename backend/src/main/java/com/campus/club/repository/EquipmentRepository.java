package com.campus.club.repository;

import com.campus.club.entity.Equipment;
import com.campus.club.entity.EquipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    @Query("""
            select e from Equipment e
            where (:keyword = '' or lower(e.name) like lower(concat('%', :keyword, '%'))
                   or lower(e.location) like lower(concat('%', :keyword, '%'))
                   or lower(coalesce(e.description, '')) like lower(concat('%', :keyword, '%')))
              and (:categoryId is null or e.category.id = :categoryId)
              and (:status is null or e.status = :status)
              and (:availableOnly = false
                   or (e.status = :availableStatus and e.availableStock > 0))
            """)
    Page<Equipment> search(@Param("keyword") String keyword,
                           @Param("categoryId") Long categoryId,
                           @Param("status") EquipmentStatus status,
                           @Param("availableOnly") boolean availableOnly,
                           @Param("availableStatus") EquipmentStatus availableStatus,
                           Pageable pageable);

    List<Equipment> findTop6ByStatusAndAvailableStockGreaterThanOrderByCreatedAtDesc(
            EquipmentStatus status, int availableStock);

    long countByStatus(EquipmentStatus status);

    @Query("select coalesce(sum(e.totalStock), 0) from Equipment e")
    long sumTotalStock();

    @Query("select coalesce(sum(e.availableStock), 0) from Equipment e")
    long sumAvailableStock();

    @Query("select e.category.name, count(e) from Equipment e group by e.category.name order by count(e) desc")
    List<Object[]> countGroupByCategory();
}
