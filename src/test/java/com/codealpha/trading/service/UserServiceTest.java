package com.codealpha.trading.service;

import com.codealpha.trading.dto.request.LoginRequest;
import com.codealpha.trading.dto.request.RegisterUserRequest;
import com.codealpha.trading.dto.response.UserResponse;
import com.codealpha.trading.exception.AuthenticationException;
import com.codealpha.trading.exception.UserAlreadyExistsException;
import com.codealpha.trading.exception.UserNotFoundException;
import com.codealpha.trading.model.User;
import com.codealpha.trading.repository.UserRepository;
import com.codealpha.trading.service.impl.UserServiceImpl;
import com.codealpha.trading.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class UserServiceTest {

    private UserService userService;
    private InMemoryUserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        userService = new UserServiceImpl(userRepository);
    }

    @Test
    void testThat_userCanRegisterWithValidDetails() {
        RegisterUserRequest request = new RegisterUserRequest("alice", "secret123", "5000.00");
        UserResponse response = userService.register(request);

        assertThat(response.getUsername()).isEqualTo("alice");
        assertThat(response.getBalance()).isEqualByComparingTo("5000.00");
        assertThat(response.getUserId()).isNotBlank();
    }

    @Test
    void testThat_registrationFailsWhenUsernameAlreadyExists() {
        userService.register(new RegisterUserRequest("alice", "pass", "1000.00"));

        assertThatThrownBy(() -> userService.register(new RegisterUserRequest("alice", "other", "500.00")))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    void testThat_registrationFailsWithBlankUsername() {
        assertThatThrownBy(() -> userService.register(new RegisterUserRequest("", "pass", "1000.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testThat_registrationFailsWithBlankPassword() {
        assertThatThrownBy(() -> userService.register(new RegisterUserRequest("alice", "", "1000.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testThat_registrationFailsWithNegativeBalance() {
        assertThatThrownBy(() -> userService.register(new RegisterUserRequest("alice", "pass", "-100.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testThat_registrationFailsWithNonNumericBalance() {
        assertThatThrownBy(() -> userService.register(new RegisterUserRequest("alice", "pass", "abc")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testThat_userCanLoginWithCorrectCredentials() {
        userService.register(new RegisterUserRequest("alice", "secret123", "1000.00"));
        UserResponse response = userService.login(new LoginRequest("alice", "secret123"));

        assertThat(response.getUsername()).isEqualTo("alice");
    }

    @Test
    void testThat_loginFailsWithWrongPassword() {
        userService.register(new RegisterUserRequest("alice", "secret123", "1000.00"));

        assertThatThrownBy(() -> userService.login(new LoginRequest("alice", "wrongpass")))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void testThat_loginFailsWithUnknownUsername() {
        assertThatThrownBy(() -> userService.login(new LoginRequest("nobody", "pass")))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void testThat_getProfileReturnsCorrectUser() {
        UserResponse registered = userService.register(new RegisterUserRequest("bob", "pass", "2000.00"));
        UserResponse profile = userService.getProfile(registered.getUserId());

        assertThat(profile.getUsername()).isEqualTo("bob");
        assertThat(profile.getBalance()).isEqualByComparingTo("2000.00");
    }

    @Test
    void testThat_getProfileThrowsForUnknownUserId() {
        assertThatThrownBy(() -> userService.getProfile("nonexistent-id"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void testThat_passwordIsStoredAsHashNotPlainText() {
        userService.register(new RegisterUserRequest("alice", "secret123", "1000.00"));
        User stored = userRepository.findByUsername("alice").orElseThrow();

        assertThat(stored.getPasswordHash()).isNotEqualTo("secret123");
        assertThat(stored.getPasswordHash()).isEqualTo(PasswordUtil.hash("secret123"));
    }

    static class InMemoryUserRepository implements UserRepository {
        private final Map<String, User> store = new LinkedHashMap<>();

        @Override
        public void save(User user) { store.put(user.getUserId(), user); }

        @Override
        public void update(User user) { store.put(user.getUserId(), user); }

        @Override
        public Optional<User> findById(String userId) { return Optional.ofNullable(store.get(userId)); }

        @Override
        public Optional<User> findByUsername(String username) {
            return store.values().stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst();
        }

        @Override
        public List<User> findAll() { return new ArrayList<>(store.values()); }

        @Override
        public boolean existsByUsername(String username) { return findByUsername(username).isPresent(); }
    }
}
