package com.campus.club.service;

import com.campus.club.common.BizException;
import com.campus.club.common.PageResult;
import com.campus.club.dto.EquipmentRequest;
import com.campus.club.dto.EquipmentVO;
import com.campus.club.entity.Category;
import com.campus.club.entity.Equipment;
import com.campus.club.entity.EquipmentStatus;
import com.campus.club.repository.BorrowRequestRepository;
import com.campus.club.repository.EquipmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final CategoryService categoryService;
    private final BorrowRequestRepository borrowRequestRepository;

    public EquipmentService(EquipmentRepository equipmentRepository,
                            CategoryService categoryService,
                            BorrowRequestRepository borrowRequestRepository) {
        this.equipmentRepository = equipmentRepository;
        this.categoryService = categoryService;
        this.borrowRequestRepository = borrowRequestRepository;
    }

    @Transactional(readOnly = true)
    public PageResult<EquipmentVO> search(String keyword, Long categoryId, EquipmentStatus status,
                                          boolean availableOnly, int page, int size) {
        String word = keyword == null ? "" : keyword.trim();
        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Equipment> result = equipmentRepository.search(word, categoryId, status,
                availableOnly, EquipmentStatus.AVAILABLE, pageable);
        return PageResult.of(result.getContent().stream().map(EquipmentVO::from).toList(), result);
    }

    @Transactional(readOnly = true)
    public EquipmentVO get(Long id) {
        return EquipmentVO.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Equipment getEntity(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new BizException("物资不存在或已被删除"));
    }

    @Transactional(readOnly = true)
    public List<EquipmentVO> latestAvailable() {
        return equipmentRepository
                .findTop6ByStatusAndAvailableStockGreaterThanOrderByCreatedAtDesc(
                        EquipmentStatus.AVAILABLE, 0)
                .stream().map(EquipmentVO::from).toList();
    }

    @Transactional
    public EquipmentVO create(EquipmentRequest request) {
        Category category = categoryService.getById(request.categoryId());
        Equipment equipment = new Equipment();
        equipment.setName(request.name().trim());
        equipment.setCategory(category);
        equipment.setDescription(request.description() == null ? null : request.description().trim());
        equipment.setLocation(request.location().trim());
        equipment.setTotalStock(request.totalStock());
        equipment.setAvailableStock(request.totalStock());
        equipment.setStatus(request.status() == null ? EquipmentStatus.AVAILABLE : request.status());
        return EquipmentVO.from(equipmentRepository.save(equipment));
    }

    @Transactional
    public EquipmentVO update(Long id, EquipmentRequest request) {
        Equipment equipment = getEntity(id);
        int oldTotal = equipment.getTotalStock();
        int oldAvailable = equipment.getAvailableStock();
        int reserved = Math.max(0, oldTotal - oldAvailable);
        if (request.totalStock() < reserved) {
            throw new BizException("库存总数不能低于已借出和待领用的数量（当前占用 " + reserved + " 件）");
        }
        Category category = categoryService.getById(request.categoryId());
        equipment.setName(request.name().trim());
        equipment.setCategory(category);
        equipment.setDescription(request.description() == null ? null : request.description().trim());
        equipment.setLocation(request.location().trim());
        equipment.setTotalStock(request.totalStock());
        equipment.setAvailableStock(request.totalStock() - reserved);
        if (request.status() != null) {
            equipment.setStatus(request.status());
        }
        return EquipmentVO.from(equipmentRepository.save(equipment));
    }

    @Transactional
    public void delete(Long id) {
        Equipment equipment = getEntity(id);
        if (borrowRequestRepository.existsByEquipmentId(id)) {
            throw new BizException("该物资已有借用记录，无法删除，可将状态改为「已停用」");
        }
        equipmentRepository.delete(equipment);
    }

    private int normalizePage(int page) {
        return Math.max(page, 1) - 1;
    }

    private int normalizeSize(int size) {
        if (size <= 0) {
            return 8;
        }
        return Math.min(size, 50);
    }
}
