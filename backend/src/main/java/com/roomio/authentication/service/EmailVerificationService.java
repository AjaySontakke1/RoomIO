package com.roomio.authentication.service;

import com.roomio.authentication.entity.EmailVerificationToken;
import com.roomio.authentication.repository.EmailVerificationTokenRepository;
import com.roomio.user.entity.User;
import com.roomio.user.enums.UserStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    public EmailVerificationService(
            EmailVerificationTokenRepository tokenRepository,
            JavaMailSender mailSender) {

        this.tokenRepository = tokenRepository;
        this.mailSender = mailSender;
    }

    // Generate token and send verification email
    @Transactional
    public void sendVerificationEmail(User user) {

        String token = UUID.randomUUID().toString();

        EmailVerificationToken verificationToken =
                tokenRepository.findByUserId(user.getId())
                        .orElse(new EmailVerificationToken());

        verificationToken.setUser(user);
        verificationToken.setTokenHash(hashToken(token));
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusHours(24)
        );
        verificationToken.setUsedAt(null);

        tokenRepository.save(verificationToken);

        String verificationLink =
                baseUrl + "/api/auth/verify-email?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(user.getEmail());
        message.setSubject("Verify your RoomIO Email");
        message.setText(
                "Hello " + user.getFullName() + ",\n\n"
                        + "Welcome to RoomIO!\n\n"
                        + "Please click the link below to verify your email:\n\n"
                        + verificationLink + "\n\n"
                        + "This link expires in 24 hours.\n\n"
                        + "RoomIO Team"
        );

        mailSender.send(message);
    }

    // Verify email using the token
    @Transactional
    public void verifyEmail(String token) {

        String tokenHash = hashToken(token);

        EmailVerificationToken verificationToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Invalid verification link"
                        ));

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification link already used"
            );
        }

        if (verificationToken.getExpiresAt()
                .isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Verification link expired"
            );
        }

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        user.setAccountStatus(UserStatus.ACTIVE);

        verificationToken.setUsedAt(LocalDateTime.now());
    }

    // Convert original token into SHA-256 hash
    private String hashToken(String token) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to generate token hash", exception
            );
        }
    }
}
