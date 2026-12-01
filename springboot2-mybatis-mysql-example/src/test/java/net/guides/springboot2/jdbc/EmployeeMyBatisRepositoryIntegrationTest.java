package net.guides.springboot2.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import net.guides.springboot2.jdbc.model.Employee;
import net.guides.springboot2.jdbc.repository.EmployeeMyBatisRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestApplication.class)
@Transactional
class EmployeeMyBatisRepositoryIntegrationTest {

	@Autowired
	private EmployeeMyBatisRepository employeeRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void performsEmployeeCrudAgainstMySql() {
		long id = 20001L;
		Employee employee = new Employee(id, "Ada", "Lovelace", "ada@example.com");

		assertThat(employeeRepository.insert(employee)).isEqualTo(1);
		assertThat(employeeRepository.findById(id)).extracting(Employee::getId).isEqualTo(id);
		assertThat(employeeRepository.findAll()).extracting(Employee::getId).contains(id);

		employee.setEmailId("ada.updated@example.com");
		assertThat(employeeRepository.update(employee)).isEqualTo(1);
		assertThat(jdbcTemplate.queryForObject(
				"SELECT email_address FROM employees WHERE id = ?", String.class, id))
				.isEqualTo("ada.updated@example.com");

		assertThat(employeeRepository.deleteById(id)).isEqualTo(1);
		assertThat(employeeRepository.findById(id)).isNull();
	}
}
