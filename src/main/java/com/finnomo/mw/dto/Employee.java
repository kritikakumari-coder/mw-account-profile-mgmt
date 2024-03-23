package com.finnomo.mw.dto;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Component
public class Employee {

	
	private String name;
	private int age;
	
	public List<Employee> getEmployees() {
		List<Employee> employees = new ArrayList<>();
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		employees.add(new Employee("John", 30));
		employees.add(new Employee("Alice", 25));
		// Add more employees as needed
		return employees;
	}

}
