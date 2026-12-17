// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.repository;

import com.bit235.wiki.model.Admin;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for storing admin accounts.
 * The service layer only depends on this interface, not on how data is stored.
 */
public interface AdminRepository {

    Optional<Admin> findByUsername(String username);

    List<Admin> findAll();

    Admin save(Admin admin);
}
