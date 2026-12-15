package com.campus.club.service;

import com.campus.club.common.AuthContext;
import com.campus.club.common.BizException;
import com.campus.club.common.LoginUser;
import com.campus.club.dto.ReviewRequest;
import com.campus.club.entity.BorrowRequest;
import com.campus.club.entity.BorrowStatus;
import com.campus.club.entity.Category;
import com.campus.club.entity.Equipment;
import com.campus.club.entity.EquipmentStatus;
import com.campus.club.entity.User;
import com.campus.club.repository.BorrowRequestRepository;
import com.campus.club.repository.EquipmentRepository;
import com.campus.club.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private BorrowRequestRepository borrowRequestRepository;
    @Mock
    private EquipmentRepository equipmentRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BorrowService borrowService;

    private User admin;
    private User applicant;
    private Equipment equipment;
    private BorrowRequest borrow;

    @BeforeEach
    void setUp() {
        admin = new User();
        admin.setId(1L);
        admin.setUsername("tl");
        admin.setRealName("陶磊");
        admin.setRole("ADMIN");

        applicant = new User();
        applicant.setId(2L);
        applicant.setUsername("zhangsan");
        applicant.setRealName("张三");
        applicant.setPhone("13800000002");
        applicant.setRole("USER");

        Category category = new Category();
        category.setName("音响灯光");
        category.setIcon("🔊");

        equipment = new Equipment();
        equipment.setId(1L);
        equipment.setName("无线手持麦克风");
        equipment.setCategory(category);
        equipment.setTotalStock(6);
        equipment.setAvailableStock(6);
        equipment.setStatus(EquipmentStatus.AVAILABLE);

        borrow = new BorrowRequest();
        borrow.setId(10L);
        borrow.setEquipment(equipment);
        borrow.setApplicant(applicant);
        borrow.setQuantity(2);
        borrow.setDueDate(LocalDate.now().plusDays(3));
        borrow.setPurpose("社团例会");
        borrow.setStatus(BorrowStatus.PENDING);
    }

    @AfterEach
    void tearDown() {
        AuthContext.clear();
    }

    @Test
    void approvingRequestReservesStockAndRecordsReviewer() {
        AuthContext.set(new LoginUser(1L, "tl", "ADMIN"));
        when(borrowRequestRepository.findById(10L)).thenReturn(Optional.of(borrow));
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(borrowRequestRepository.save(any(BorrowRequest.class))).thenAnswer(i -> i.getArgument(0));

        var result = borrowService.review(10L, new ReviewRequest(true, "同意"));

        assertEquals("APPROVED", result.status());
        assertEquals(4, equipment.getAvailableStock());
        assertEquals(admin, borrow.getReviewer());
        verify(equipmentRepository).save(equipment);
        verify(borrowRequestRepository).save(borrow);
    }

    @Test
    void returningBorrowedEquipmentRestoresStock() {
        AuthContext.set(new LoginUser(1L, "tl", "ADMIN"));
        equipment.setAvailableStock(4);
        borrow.setStatus(BorrowStatus.BORROWED);
        when(borrowRequestRepository.findById(10L)).thenReturn(Optional.of(borrow));
        when(borrowRequestRepository.save(any(BorrowRequest.class))).thenAnswer(i -> i.getArgument(0));

        var result = borrowService.returnEquipment(10L);

        assertEquals("RETURNED", result.status());
        assertEquals(6, equipment.getAvailableStock());
        verify(equipmentRepository).save(equipment);
    }

    @Test
    void cancellingApprovedRequestReleasesReservedStock() {
        AuthContext.set(new LoginUser(2L, "zhangsan", "USER"));
        equipment.setAvailableStock(4);
        borrow.setStatus(BorrowStatus.APPROVED);
        when(borrowRequestRepository.findById(10L)).thenReturn(Optional.of(borrow));
        when(borrowRequestRepository.save(any(BorrowRequest.class))).thenAnswer(i -> i.getArgument(0));

        var result = borrowService.cancel(10L);

        assertEquals("CANCELLED", result.status());
        assertEquals(6, equipment.getAvailableStock());
        verify(equipmentRepository).save(equipment);
    }

    @Test
    void normalUserCannotReviewRequest() {
        AuthContext.set(new LoginUser(2L, "zhangsan", "USER"));

        assertThrows(BizException.class,
                () -> borrowService.review(10L, new ReviewRequest(true, "越权审核")));

        verify(borrowRequestRepository, never()).save(any());
    }
}
