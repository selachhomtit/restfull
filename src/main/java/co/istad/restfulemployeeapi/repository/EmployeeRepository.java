package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {

    boolean existsByEmail(String email);

    // Used on update: another employee (different id) already owns this email
    boolean existsByEmailAndIdNot(String email, String id);

    List<Employee> findBySalaryGreaterThan(BigDecimal salary);

    List<Employee> findByNameStartsWithIgnoreCase(String name);

    // Native SQL
    @Query(value = "select * from employees where name = :name", nativeQuery = true)
    Optional<Employee> getByName(@Param("name") String name);

    // JPQL
    @Query("select e from Employee e where e.hireDate = :hireDate")
    Optional<Employee> getByHireDate(@Param("hireDate") LocalDate hireDate);

    @Modifying(clearAutomatically = true)
    @Query("update Employee e set e.isActive = :status where e.id = :id")
    void updateEmployeeStatus(@Param("id") String id, @Param("status") Boolean status);

}
