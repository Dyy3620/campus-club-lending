package com.campus.club.service;

import com.campus.club.dto.StatsVO;
import com.campus.club.entity.BorrowStatus;
import com.campus.club.repository.BorrowRequestRepository;
import com.campus.club.repository.EquipmentRepository;
import com.campus.club.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final EquipmentRepository equipmentRepository;
    private final BorrowRequestRepository borrowRequestRepository;
    private final UserRepository userRepository;

    public StatsService(EquipmentRepository equipmentRepository,
                        BorrowRequestRepository borrowRequestRepository,
                        UserRepository userRepository) {
        this.equipmentRepository = equipmentRepository;
        this.borrowRequestRepository = borrowRequestRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public StatsVO overview() {
        StatsVO vo = new StatsVO();
        vo.setTotalEquipment(equipmentRepository.count());
        vo.setTotalStock(equipmentRepository.sumTotalStock());
        vo.setAvailableStock(equipmentRepository.sumAvailableStock());
        vo.setTotalUsers(userRepository.count());
        vo.setTotalRequests(borrowRequestRepository.count());
        vo.setPendingCount(borrowRequestRepository.countByStatus(BorrowStatus.PENDING));
        vo.setApprovedCount(borrowRequestRepository.countByStatus(BorrowStatus.APPROVED));
        vo.setRejectedCount(borrowRequestRepository.countByStatus(BorrowStatus.REJECTED));
        vo.setBorrowedCount(borrowRequestRepository.countByStatus(BorrowStatus.BORROWED));
        vo.setReturnedCount(borrowRequestRepository.countByStatus(BorrowStatus.RETURNED));
        vo.setCancelledCount(borrowRequestRepository.countByStatus(BorrowStatus.CANCELLED));
        vo.setOverdueCount(borrowRequestRepository.countOverdue(BorrowStatus.BORROWED, LocalDate.now()));

        vo.setCategoryStats(toNameValues(equipmentRepository.countGroupByCategory()));
        vo.setStatusStats(toStatusValues(borrowRequestRepository.countGroupByStatus()));
        vo.setMonthlyStats(buildMonthlyStats());
        vo.setTopEquipment(toTopEquipment(borrowRequestRepository.topEquipment(PageRequest.of(0, 5))));
        return vo;
    }

    private List<StatsVO.NameValue> toNameValues(List<Object[]> rows) {
        List<StatsVO.NameValue> list = new ArrayList<>();
        for (Object[] row : rows) {
            list.add(new StatsVO.NameValue(row[0] == null ? "未分类" : String.valueOf(row[0]),
                    ((Number) row[1]).longValue()));
        }
        return list;
    }

    private List<StatsVO.NameValue> toStatusValues(List<Object[]> rows) {
        List<StatsVO.NameValue> list = new ArrayList<>();
        for (Object[] row : rows) {
            BorrowStatus status = (BorrowStatus) row[0];
            list.add(new StatsVO.NameValue(status.getLabel(), ((Number) row[1]).longValue()));
        }
        return list;
    }

    private List<StatsVO.NameValue> toTopEquipment(List<Object[]> rows) {
        List<StatsVO.NameValue> list = new ArrayList<>();
        for (Object[] row : rows) {
            list.add(new StatsVO.NameValue(String.valueOf(row[0]), ((Number) row[1]).longValue()));
        }
        return list;
    }

    private List<StatsVO.MonthValue> buildMonthlyStats() {
        YearMonth current = YearMonth.now();
        YearMonth start = current.minusMonths(5);
        LocalDateTime startTime = start.atDay(1).atStartOfDay();
        Map<YearMonth, Long> counts = new HashMap<>();
        for (Object[] row : borrowRequestRepository.countGroupByMonth(startTime)) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            counts.put(YearMonth.of(year, month), ((Number) row[2]).longValue());
        }
        List<StatsVO.MonthValue> list = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            YearMonth month = start.plusMonths(i);
            list.add(new StatsVO.MonthValue(month.toString(), counts.getOrDefault(month, 0L)));
        }
        return list;
    }
}
