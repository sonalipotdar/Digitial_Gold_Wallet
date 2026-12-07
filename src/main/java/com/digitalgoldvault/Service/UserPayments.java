
package com.digitalgoldvault.Service;

import com.digitalgoldvault.DTO.PaymentHistoryDTO;
import com.digitalgoldvault.DTO.PaymentHistoryDTO.PaymentDetails;
import com.digitalgoldvault.Entity.User;
import com.digitalgoldvault.Repository.PaymentsRepository;
import com.digitalgoldvault.Repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserPayments {

    private final UserRepository userRepository;
    private final PaymentsRepository paymentsRepository;

    public UserPayments(
            UserRepository userRepository,
            PaymentsRepository paymentsRepository
    ) {
        this.userRepository = userRepository;
        this.paymentsRepository = paymentsRepository;
    }

    @Transactional(readOnly = true)
    public PaymentHistoryDTO getUserPayments(Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        List<PaymentDetails> payments = paymentsRepository
                .findByUser_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(payment -> new PaymentDetails(
                        payment.getAmount(),
                        payment.getPaymentStatus(),
                        payment.getTransactionType(),
                        payment.getPaymentMethod(),
                        payment.getCreatedAt()
                ))
                .toList();

        return new PaymentHistoryDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                payments
        );
    }
}
