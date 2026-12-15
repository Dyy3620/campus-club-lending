package com.campus.club.service;

import com.campus.club.common.AuthContext;
import com.campus.club.common.BizException;
import com.campus.club.common.LoginUser;
import com.campus.club.common.PageResult;
import com.campus.club.dto.BorrowRequestCreate;
import com.campus.club.dto.BorrowRequestVO;
import com.campus.club.dto.ReviewRequest;
import com.campus.club.entity.BorrowRequest;
import com.campus.club.entity.BorrowStatus;
import com.campus.club.entity.Equipment;
import com.campus.club.entity.EquipmentStatus;
import com.campus.club.entity.User;
import com.campus.club.repository.BorrowRequestRepository;
import com.campus.club.repository.EquipmentRepository;
import com.campus.club.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

@Service
public class BorrowService {

    private static final Set<BorrowStatus> ACTIVE_STATUSES =
            EnumSet.of(BorrowStatus.PENDING, BorrowStatus.APPROVED, BorrowStatus.BORROWED);

    private final BorrowRequestRepository borrowRequestRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    public BorrowService(BorrowRequestRepository borrowRequestRepository,
                         EquipmentRepository equipmentRepository,
                         UserRepository userRepository) {
        this.borrowRequestRepository = borrowRequestRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BorrowRequestVO create(BorrowRequestCreate request) {
        LoginUser login = AuthContext.requireUser();
        User applicant = userRepository.findById(login.id())
                .orElseThrow(() -> new BizException("用户不存在"));
        Equipment equipment = equipmentRepository.findById(request.equipmentId())
                .orElseThrow(() -> new BizException("物资不存在或已被删除"));
        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new BizException("该物资当前" + equipment.getStatus().getLabel() + "，暂不接受借用");
        }
        if (request.quantity() > equipment.getAvailableStock()) {
            throw new BizException("可借数量不足，当前仅剩 " + equipment.getAvailableStock() + " 件");
        }
        if (request.dueDate().isBefore(LocalDate.now())) {
            throw new BizException("归还日期不能早于今天");
        }
        if (borrowRequestRepository.existsByApplicantIdAndEquipmentIdAndStatusIn(
                login.id(), equipment.getId(), ACTIVE_STATUSES)) {
            throw new BizException("你对这件物资已有进行中的申请，请先处理");
        }
        BorrowRequest borrow = new BorrowRequest();
        borrow.setEquipment(equipment);
        borrow.setApplicant(applicant);
        borrow.setQuantity(request.quantity());
        borrow.setPurpose(request.purpose().trim());
        borrow.setDueDate(request.dueDate());
        borrow.setStatus(BorrowStatus.PENDING);
        return toVO(borrowRequestRepository.save(borrow));
    }

    @Transactional(readOnly = true)
    public PageResult<BorrowRequestVO> myRequests(BorrowStatus status, int page, int size) {
        LoginUser login = AuthContext.requireUser();
        Pageable pageable = pageable(page, size);
        Page<BorrowRequest> result = status == null
                ? borrowRequestRepository.findByApplicantIdOrderByCreatedAtDesc(login.id(), pageable)
                : borrowRequestRepository.findByApplicantIdAndStatusOrderByCreatedAtDesc(
                        login.id(), status, pageable);
        return PageResult.of(result.getContent().stream().map(this::toVO).toList(), result);
    }

    @Transactional(readOnly = true)
    public PageResult<BorrowRequestVO> adminSearch(BorrowStatus status, String keyword, int page, int size) {
        AuthContext.requireAdmin();
        Pageable pageable = pageable(page, size);
        String word = keyword == null ? "" : keyword.trim();
        Page<BorrowRequest> result = borrowRequestRepository.searchAll(status, word, pageable);
        return PageResult.of(result.getContent().stream().map(this::toVO).toList(), result);
    }

    @Transactional
    public BorrowRequestVO cancel(Long id) {
        LoginUser login = AuthContext.requireUser();
        BorrowRequest borrow = getRequest(id);
        boolean owner = borrow.getApplicant().getId().equals(login.id());
        if (!owner && !login.isAdmin()) {
            throw new BizException("只能取消自己的借用申请");
        }
        if (borrow.getStatus() == BorrowStatus.PENDING) {
            borrow.setStatus(BorrowStatus.CANCELLED);
        } else if (borrow.getStatus() == BorrowStatus.APPROVED) {
            restoreStock(borrow);
            borrow.setStatus(BorrowStatus.CANCELLED);
        } else if (borrow.getStatus() == BorrowStatus.BORROWED) {
            throw new BizException("借用中的物资请通过归还流程处理");
        } else {
            throw new BizException("当前状态为「" + borrow.getStatus().getLabel() + "」，无法取消");
        }
        return toVO(borrowRequestRepository.save(borrow));
    }

    @Transactional
    public BorrowRequestVO review(Long id, ReviewRequest request) {
        LoginUser login = AuthContext.requireAdmin();
        BorrowRequest borrow = getRequest(id);
        if (borrow.getStatus() != BorrowStatus.PENDING) {
            throw new BizException("该申请已处理过，无需重复审核");
        }
        Equipment equipment = borrow.getEquipment();
        if (request.approve()) {
            if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
                throw new BizException("物资当前" + equipment.getStatus().getLabel() + "，无法通过申请");
            }
            if (borrow.getQuantity() > equipment.getAvailableStock()) {
                throw new BizException("可借数量不足，无法通过该申请");
            }
            equipment.setAvailableStock(equipment.getAvailableStock() - borrow.getQuantity());
            equipmentRepository.save(equipment);
            borrow.setStatus(BorrowStatus.APPROVED);
        } else {
            borrow.setStatus(BorrowStatus.REJECTED);
        }
        User reviewer = userRepository.findById(login.id())
                .orElseThrow(() -> new BizException("审核人不存在"));
        borrow.setReviewer(reviewer);
        borrow.setReviewRemark(request.remark() == null ? null : request.remark().trim());
        borrow.setReviewedAt(LocalDateTime.now());
        return toVO(borrowRequestRepository.save(borrow));
    }

    @Transactional
    public BorrowRequestVO pickup(Long id) {
        AuthContext.requireAdmin();
        BorrowRequest borrow = getRequest(id);
        if (borrow.getStatus() != BorrowStatus.APPROVED) {
            throw new BizException("只有已通过且待领用的申请才能办理借出");
        }
        borrow.setStatus(BorrowStatus.BORROWED);
        borrow.setBorrowedAt(LocalDateTime.now());
        return toVO(borrowRequestRepository.save(borrow));
    }

    @Transactional
    public BorrowRequestVO returnEquipment(Long id) {
        AuthContext.requireAdmin();
        BorrowRequest borrow = getRequest(id);
        if (borrow.getStatus() != BorrowStatus.BORROWED) {
            throw new BizException("只有借用中的申请才能办理归还");
        }
        restoreStock(borrow);
        borrow.setStatus(BorrowStatus.RETURNED);
        borrow.setReturnedAt(LocalDateTime.now());
        return toVO(borrowRequestRepository.save(borrow));
    }

    private void restoreStock(BorrowRequest borrow) {
        Equipment equipment = borrow.getEquipment();
        int restored = Math.min(equipment.getTotalStock(),
                equipment.getAvailableStock() + borrow.getQuantity());
        equipment.setAvailableStock(restored);
        equipmentRepository.save(equipment);
    }

    private BorrowRequest getRequest(Long id) {
        return borrowRequestRepository.findById(id)
                .orElseThrow(() -> new BizException("借用申请不存在"));
    }

    private BorrowRequestVO toVO(BorrowRequest borrow) {
        return BorrowRequestVO.from(borrow, LocalDate.now());
    }

    private Pageable pageable(int page, int size) {
        int p = Math.max(page, 1) - 1;
        int s = size <= 0 ? 8 : Math.min(size, 50);
        return PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
