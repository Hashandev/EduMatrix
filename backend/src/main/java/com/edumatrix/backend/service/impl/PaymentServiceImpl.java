package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.PaymentDTO;
import com.edumatrix.backend.dto.PaymentRequest;
import com.edumatrix.backend.model.CourseClass;
import com.edumatrix.backend.model.Enrollment;
import com.edumatrix.backend.model.EnrollmentStatus;
import com.edumatrix.backend.model.Payment;
import com.edumatrix.backend.model.PaymentItemType;
import com.edumatrix.backend.model.PaymentMethod;
import com.edumatrix.backend.model.PaymentStatus;
import com.edumatrix.backend.model.StudyPack;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.repository.EnrollmentRepository;
import com.edumatrix.backend.repository.PaymentRepository;
import com.edumatrix.backend.repository.StudyPackRepository;
import com.edumatrix.backend.service.DeliveryService;
import com.edumatrix.backend.service.PaymentService;

// Logic for "Payment History", demo card payments and approving bank slips
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CourseClassRepository courseClassRepository;
    private final StudyPackRepository studyPackRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final DeliveryService deliveryService;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              CourseClassRepository courseClassRepository,
                              StudyPackRepository studyPackRepository,
                              EnrollmentRepository enrollmentRepository,
                              DeliveryService deliveryService) {
        this.paymentRepository = paymentRepository;
        this.courseClassRepository = courseClassRepository;
        this.studyPackRepository = studyPackRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.deliveryService = deliveryService;
    }

    // Student adds a payment. The amount comes from the database, not from the student.
    // BANK -> PENDING until the admin checks the slip
    // CARD -> a demo payment for this project, so it is approved at once
    @Override
    public PaymentDTO addPayment(String userId, PaymentRequest request) {
        boolean isBank = request.getMethod() == PaymentMethod.BANK;
        String slipUrl = request.getSlipUrl();
        if (isBank && (slipUrl == null || slipUrl.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A bank transfer needs a slip");
        }

        double amount = findPrice(request.getItemType(), request.getItemId());

        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setItemType(request.getItemType());
        payment.setItemId(request.getItemId());
        payment.setMethod(request.getMethod());
        payment.setAmount(amount);
        payment.setSlipUrl(isBank ? slipUrl : null);
        payment.setStatus(isBank ? PaymentStatus.PENDING : PaymentStatus.APPROVED);
        payment.setCreatedAt(Instant.now());

        Payment saved = paymentRepository.save(payment);

        if (!isBank) {
            giveAccess(saved);
        }
        return convertToDTO(saved);
    }

    // Payment history, newest first, one page at a time
    @Override
    public List<PaymentDTO> getMyPayments(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return paymentRepository.findByUserId(userId, pageable)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Every payment (ADMIN)
    @Override
    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll(Sort.by("createdAt").descending())
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Admin accepts the bank slip.
    // CLASS      -> the student's enrollment becomes ACTIVE
    // STUDY_PACK -> a new delivery is started
    @Override
    public PaymentDTO approvePayment(String id) {
        Payment payment = findPendingPaymentOrThrow(id);
        payment.setStatus(PaymentStatus.APPROVED);
        Payment saved = paymentRepository.save(payment);
        giveAccess(saved);
        return convertToDTO(saved);
    }

    // Admin does not accept the bank slip
    @Override
    public PaymentDTO rejectPayment(String id) {
        Payment payment = findPendingPaymentOrThrow(id);
        payment.setStatus(PaymentStatus.REJECTED);
        return convertToDTO(paymentRepository.save(payment));
    }

    // ---------- Helper methods ----------

    // What happens after a payment is APPROVED (used by card payments and by approvePayment)
    // CLASS      -> the student's enrollment becomes ACTIVE
    // STUDY_PACK -> a new delivery is started
    private void giveAccess(Payment payment) {
        if (payment.getItemType() == PaymentItemType.CLASS) {
            activateEnrollment(payment.getUserId(), payment.getItemId());
        } else {
            deliveryService.createDelivery(payment.getUserId(), payment.getItemId());
        }
    }

    // Get the real price of the class or the study pack (404 if it does not exist)
    private double findPrice(PaymentItemType itemType, String itemId) {
        if (itemType == PaymentItemType.CLASS) {
            CourseClass courseClass = courseClassRepository.findById(itemId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Class not found with id: " + itemId));
            return courseClass.getMonthlyFee();
        } else {
            StudyPack studyPack = studyPackRepository.findById(itemId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Study pack not found with id: " + itemId));
            return studyPack.getPrice();
        }
    }

    // Find the payment. Only a PENDING payment can be approved or rejected.
    private Payment findPendingPaymentOrThrow(String id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found with id: " + id));
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This payment is already " + payment.getStatus());
        }
        return payment;
    }

    // Make the enrollment ACTIVE. If the student did not enroll first, make a new one.
    private void activateEnrollment(String userId, String classId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndClassId(userId, classId)
                .orElse(new Enrollment());

        enrollment.setUserId(userId);
        enrollment.setClassId(classId);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        if (enrollment.getJoinedDate() == null) {
            enrollment.setJoinedDate(Instant.now());
        }
        enrollmentRepository.save(enrollment);
    }

    // Model -> DTO
    private PaymentDTO convertToDTO(Payment payment) {
        // Old payments saved before we added "method" were all bank slips
        PaymentMethod method = payment.getMethod();
        if (method == null) {
            method = PaymentMethod.BANK;
        }
        return new PaymentDTO(
                payment.getId(),
                payment.getUserId(),
                payment.getItemType(),
                payment.getItemId(),
                method,
                payment.getAmount(),
                payment.getSlipUrl(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}
