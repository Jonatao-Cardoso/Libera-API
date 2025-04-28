package com.libera.app.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libera.app.user.roles.UserRole;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	Optional<User> findByPhone(String phone);

	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);

	@Query("SELECT u FROM User u JOIN u.roles r WHERE u.customerCompany.id = :companyId AND r.name = 'ADMIN'")
	Optional<User> findAdminUserByCompanyId(@Param("companyId") Long companyId);

	@Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = 'ADMIN' OR r.name = 'USER'")
	long countUsersWithAdminOrUserRole();

	@Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'ROOT' AND u.customerCompany IS NULL")
	List<User> findAllRootUsers();

	@Query("SELECT u FROM User u WHERE u.customerCompany.id = :companyId")
	List<User> findAllUsersByCompanyId(@Param("companyId") Long companyId);

	@Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'ROOT' AND u.customerCompany IS NULL AND u.fullname LIKE CONCAT('%', :name, '%')")
	List<User> listAllUsersRootByName(@Param("name") String name);

	@Query("SELECT u FROM User u WHERE u.customerCompany.id = :companyId AND u.fullname LIKE CONCAT('%', :name, '%')")
    List<User> findAllUsersByCompanyIdAndName(@Param("companyId") Long companyId, @Param("name") String name);

}
