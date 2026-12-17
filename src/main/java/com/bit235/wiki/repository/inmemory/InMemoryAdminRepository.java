// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.repository.inmemory;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of AdminRepository.
 * Admin records are kept in a HashMap (key = id) and disappear when the app stops,
 * which is fine because the initial accounts are re-created on every start.
 */
@Repository
public class InMemoryAdminRepository implements AdminRepository {

    private final Map<Long, Admin> admins = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    @Override
    public Optional<Admin> findByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return admins.values().stream()
                .filter(admin -> admin.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public List<Admin> findAll() {
        return admins.values().stream()
                .sorted(Comparator.comparing(Admin::getId))
                .toList();
    }

    @Override
    public Admin save(Admin admin) {
        if (admin.getId() == null) {
            admin.setId(idSequence.incrementAndGet());
        }
        admins.put(admin.getId(), admin);
        return admin;
    }
}
