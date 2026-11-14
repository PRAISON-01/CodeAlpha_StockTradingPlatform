package com.codealpha.trading.repository;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.User;
import com.codealpha.trading.repository.impl.FileUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class FileUserRepositoryTest {

    @TempDir
    Path tempDir;

    private FileUserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileUserRepository(tempDir.resolve("users.csv"));
    }

    @Test
    void testThat_savedUserCanBeFoundById() {
        User user = new User("u1", "alice", "hash1", new BigDecimal("1000.00"));
        repository.save(user);

        Optional<User> found = repository.findById("u1");
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("alice");
    }

    @Test
    void testThat_savedUserCanBeFoundByUsername() {
        User user = new User("u1", "alice", "hash1", new BigDecimal("1000.00"));
        repository.save(user);

        Optional<User> found = repository.findByUsername("alice");
        assertThat(found).isPresent();
        assertThat(found.get().getUserId()).isEqualTo("u1");
    }

    @Test
    void testThat_findByIdReturnsEmptyWhenNotFound() {
        Optional<User> found = repository.findById("nonexistent");
        assertThat(found).isEmpty();
    }

    @Test
    void testThat_existsByUsernameReturnsTrueForExistingUser() {
        repository.save(new User("u1", "alice", "hash1", new BigDecimal("500.00")));
        assertThat(repository.existsByUsername("alice")).isTrue();
    }

    @Test
    void testThat_existsByUsernameReturnsFalseForMissingUser() {
        assertThat(repository.existsByUsername("nobody")).isFalse();
    }

    @Test
    void testThat_updatedUserBalanceIsPersisted() {
        User user = new User("u1", "alice", "hash1", new BigDecimal("1000.00"));
        repository.save(user);

        user.setBalance(new BigDecimal("750.00"));
        repository.update(user);

        Optional<User> found = repository.findById("u1");
        assertThat(found).isPresent();
        assertThat(found.get().getBalance()).isEqualByComparingTo("750.00");
    }

    @Test
    void testThat_findAllReturnsAllSavedUsers() {
        repository.save(new User("u1", "alice", "hash1", new BigDecimal("100.00")));
        repository.save(new User("u2", "bob", "hash2", new BigDecimal("200.00")));

        List<User> all = repository.findAll();
        assertThat(all).hasSize(2);
    }

    @Test
    void testThat_updateFailsForNonExistentUser() {
        User user = new User("ghost", "ghost", "hash", new BigDecimal("100.00"));
        assertThatThrownBy(() -> repository.update(user))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void testThat_malformedLineThrowsPersistenceException() throws Exception {
        Path file = tempDir.resolve("users.csv");
        java.nio.file.Files.writeString(file, "bad,data\n");
        FileUserRepository badRepo = new FileUserRepository(file);

        assertThatThrownBy(badRepo::findAll)
                .isInstanceOf(PersistenceException.class)
                .hasMessageContaining("Malformed");
    }
}
