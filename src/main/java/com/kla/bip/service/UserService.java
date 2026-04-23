package com.kla.bip.service;

import com.kla.bip.entity.AuditLog;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Action;
import com.kla.bip.repository.AuditLogRepository;
import com.kla.bip.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogRepository auditLogRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogRepository = auditLogRepository;
    }

    private void logAction(User actingUser, String entityName, Long entityId, Action action, String details) {
        if (actingUser == null) return;

        AuditLog log = new AuditLog();
        log.setTimestamp(LocalDateTime.now());
        log.setUser(actingUser);
        log.setEntityName(entityName);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    private String userDetails(User user) {
        if (user == null) return "Brak danych użytkownika";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String registration = user.getRegistrationDate() != null ? user.getRegistrationDate().format(formatter) : "-";
        String lastLogin = user.getLastLogin() != null ? user.getLastLogin().format(formatter) : "-";

        return "ID: " + user.getId() + "\n" +
                "Nazwa użytkownika: " + user.getUsername() + "\n" +
                "Imię: " + user.getFirstName() + "\n" +
                "Nazwisko: " + user.getLastName() + "\n" +
                "Email: " + user.getEmail() + "\n" +
                "Rola: " + user.getRole() + "\n" +
                "Zbanowany: " + (user.isBanned() ? "Tak" : "Nie") + "\n" +
                "Usunięty: " + (user.isDeleted() ? "Tak" : "Nie") + "\n" +
                "Data rejestracji: " + registration + "\n" +
                "Ostatnie logowanie: " + lastLogin;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void softDelete(User user, User actingUser) {
        String beforeDeleteInfo = userDetails(user);

        user.setDeleted(true);
        user.setUsername("DELETED-USER-" + user.getId());
        user.setEmail("DELETED-USER-" + user.getId() + "@bip.kla.com");
        user.setPassword(passwordEncoder.encode("DELETED-PASSWORD"));
        userRepository.save(user);

        logAction(actingUser, "User", user.getId(), Action.DELETE,
                "Soft delete użytkownika o ID: " + user.getId() + ".\n\nStan przed usunięciem:\n" + beforeDeleteInfo);
    }

    public void changePassword(User user, String newPassword, User actingUser) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        logAction(actingUser, "User", user.getId(), Action.PASSWORD_CHANGE,
                "Zmiana hasła użytkownika o ID: " + user.getId() + ".");
    }

    public void banUser(User user, User actingUser) {
        if (!user.isBanned()) {
            user.setBanned(true);
            userRepository.save(user);

            logAction(actingUser, "User", user.getId(), Action.USER_BANNED,
                    "Użytkownik zbanowany o ID: " + user.getId() + ".\n\n" + userDetails(user));
        }
    }

    public void unbanUser(User user, User actingUser) {
        if (user.isBanned()) {
            user.setBanned(false);
            userRepository.save(user);

            logAction(actingUser, "User", user.getId(), Action.USER_UNBANNED,
                    "Użytkownik odbanowany o ID: " + user.getId() + ".\n\n" + userDetails(user));
        }
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User update(User user, User actingUser) {
        User existing = userRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie istnieje"));

        String beforeUpdateInfo = userDetails(existing);

        String oldRole = existing.getRole();
        boolean roleChanged = !oldRole.equals(user.getRole());

        existing.setUsername(user.getUsername());
        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setEmail(user.getEmail());
        existing.setRole(user.getRole());
        existing.setBanned(user.isBanned());
        existing.setDeleted(user.isDeleted());

        User updated = userRepository.save(existing);

        String afterUpdateInfo = userDetails(updated);

        logAction(actingUser, "User", updated.getId(), Action.UPDATE,
                "Aktualizacja danych użytkownika o ID: " + updated.getId() +
                        ".\n\nStan przed:\n" + beforeUpdateInfo +
                        "\n\nStan po:\n" + afterUpdateInfo);

        if (roleChanged) {
            logAction(actingUser, "User", updated.getId(), Action.ROLE_CHANGE,
                    "Zmiana roli użytkownika o ID: " + updated.getId() +
                            " z '" + oldRole + "' na '" + user.getRole() + "'");
        }

        return updated;
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User create(User user, User actingUser) {
        User created = userRepository.save(user);

        logAction(actingUser, "User", created.getId(), Action.CREATE,
                "Utworzenie nowego użytkownika o ID: " + created.getId() + ".\n\n" + userDetails(created));

        return created;
    }

    public void changeRole(User user, String newRole, User actingUser) {
        String oldRole = user.getRole();
        if (!oldRole.equals(newRole)) {
            user.setRole(newRole);
            userRepository.save(user);

            logAction(actingUser, "User", user.getId(), Action.ROLE_CHANGE,
                    "Zmiana roli użytkownika o ID: " + user.getId() + ".\n\n" +
                            "z '" + oldRole + "' na '" + newRole + "'");
        }
    }
}
