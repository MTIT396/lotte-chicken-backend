package squid_team.project.lotte_chicken_backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;

import java.util.Optional;

@Repository
public interface JpaEmployeesRepository extends JpaRepository<JpaEmployee, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<JpaEmployee> {
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM JpaEmployee e WHERE UPPER(e.employeeCode) = UPPER(:employeeCode)")
    boolean existsEmployeeCodeIgnoreCase(@Param("employeeCode") String employeeCode);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM JpaEmployee e WHERE LOWER(e.email) = LOWER(:email)")
    boolean existsEmailIgnoreCase(@Param("email") String email);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM JpaEmployee e WHERE LOWER(e.email) = LOWER(:email) AND e.id <> :id")
    boolean existsEmailIgnoreCaseAndIdNot(@Param("email") String email, @Param("id") Long id);

    Optional<JpaEmployee> findByEmailIgnoreCase(String email);

    Optional<JpaEmployee> findByFullName(String fullName);

    default Page<JpaEmployee> search(Long storeId, EmployeeStatus status, String keyword, Pageable pageable) {
        var exact = new java.util.HashMap<String, Object>();
        exact.put("storeId", storeId);
        return findAll(SearchSpecifications.filters(keyword, status, exact, "employeeCode", "fullName", "email", "phone"), pageable);
    }


}