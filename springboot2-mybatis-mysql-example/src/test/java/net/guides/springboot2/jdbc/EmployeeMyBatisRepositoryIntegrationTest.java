package net.guides.springboot2.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import net.guides.springboot2.jdbc.model.Employee;
import net.guides.springboot2.jdbc.repository.EmployeeMyBatisRepository;

@SpringBootTest(classes = TestApplication.class)
@Transactional
class EmployeeMyBatisRepositoryIntegrationTest {

	@Autowired
	private EmployeeMyBatisRepository employees;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void findsSeededEmployees() {
		assertEquals(10001L, employees.findById(10001L).getId());
		assertTrue(employees.findAll().stream().anyMatch(employee -> employee.getId() == 10002L));
	}

	@Test
	void createsUpdatesAndDeletesAnEmployee() {
		long id = 20001L;
		Employee employee = new Employee(id, "Ada", "Lovelace", "ada@example.com");

		assertEquals(1, employees.insert(employee));
		assertEquals(id, employees.findById(id).getId());

		employee.setEmailId("ada.updated@example.com");
		assertEquals(1, employees.update(employee));
		assertEquals("ada.updated@example.com",
				jdbc.queryForObject("select email_address from employees where id = ?", String.class, id));

		assertEquals(1, employees.deleteById(id));
		assertNull(employees.findById(id));
	}
}
