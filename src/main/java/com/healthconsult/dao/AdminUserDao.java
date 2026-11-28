package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.NewProfessional;
import com.healthconsult.model.Role;
import com.healthconsult.model.UserStatus;
import com.healthconsult.model.UserSummary;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/** Admin-side access to users: listing, status changes and creating professionals. */
public interface AdminUserDao {

    /** All users, newest first. {@code role} and {@code term} are optional filters (term matches name or email). */
    List<UserSummary> search(Role role, String term) throws AppException;

    Optional<UserSummary> findSummary(int userId) throws AppException;

    void updateStatus(int userId, UserStatus status) throws AppException;

    /** Email must already be trimmed and lower-cased. */
    boolean emailExists(String email) throws AppException;

    boolean licenseExists(String licenseNo) throws AppException;

    /**
     * Inserts the users row and the professional_profiles row on the caller's connection (one transaction).
     *
     * @return the new user id
     * @throws ValidationException duplicate email (field "email") or duplicate license (field "licenseNo")
     */
    int insertProfessional(Connection c, NewProfessional p) throws AppException;
}
