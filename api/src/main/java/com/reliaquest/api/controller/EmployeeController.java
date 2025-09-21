package com.reliaquest.api.controller;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import jakarta.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<Employee, EmployeeInput> {
    
    private final EmployeeService employeeService;
    
    /**
     * Get all employees
     * GET /api/v1/employee
     */
    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.info("Received request to get all employees");
        
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            log.info("Successfully retrieved {} employees", employees.size());
            return ResponseEntity.ok(employees);
            
        } catch (Exception e) {
            log.error("Error retrieving all employees", e);
            if (e.getMessage().contains("Rate limited")) {
                return ResponseEntity.status(429).build(); 
            }
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Search employees by name fragment
     * GET /api/v1/employee/search/{searchString}
     */
    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        log.info("Received request to search employees by name: '{}'", searchString);
        
        try {
            // Validate search string
            if (searchString == null || searchString.trim().isEmpty()) {
                log.warn("Empty search string provided");
                return ResponseEntity.badRequest().build();
            }
            
            List<Employee> employees = employeeService.getEmployeesByNameSearch(searchString.trim());
            log.info("Successfully found {} employees matching '{}'", employees.size(), searchString);
            return ResponseEntity.ok(employees);
            
        } catch (Exception e) {
            log.error("Error searching employees by name: '{}'", searchString, e);
            if (e.getMessage().contains("Rate limited")) {
                return ResponseEntity.status(429).build(); 
            }
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get employee by ID
     * GET /api/v1/employee/{id}
     */
    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        log.info("Received request to get employee by ID: '{}'", id);
        
        try {
            // Validate ID
            if (id == null || id.trim().isEmpty()) {
                log.warn("Empty or null employee ID provided");
                return ResponseEntity.badRequest().build();
            }
            
            Employee employee = employeeService.getEmployeeById(id.trim());
            log.info("Successfully retrieved employee: {} (ID: {})", employee.getName(), id);
            return ResponseEntity.ok(employee);
            
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                log.warn("Employee not found with ID: '{}'", id);
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage().contains("Rate limited")) {
                log.warn("Rate limited when getting employee with ID: '{}'", id);
                return ResponseEntity.status(429).build();
            }
            log.error("Error retrieving employee by ID: '{}'", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get highest salary among all employees
     * GET /api/v1/employee/highestSalary
     */
    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("Received request to get highest employee salary");

        try {
            int highestSalary = employeeService.getHighestSalaryOfEmployees();
            log.info("Successfully retrieved highest salary: {}", highestSalary);
            return ResponseEntity.ok(highestSalary);
            
        } catch (Exception e) {
            log.error("Error retrieving highest employee salary", e);
            if (e.getMessage().contains("Rate limited")) {
                return ResponseEntity.status(429).build(); 
            }
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get top 10 highest earning employee names
     * GET /api/v1/employee/topTenHighestEarningEmployeeNames
     */
    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info("Received request to get top 10 highest earning employee names");
        
        try {
            List<String> topTenNames = employeeService.getTopTenHighestEarningEmployeeNames();
            log.info("Successfully retrieved {} top earning employee names", topTenNames.size());
            return ResponseEntity.ok(topTenNames);
            
        } catch (Exception e) {
            log.error("Error retrieving top 10 highest earning employee names", e);
            if (e.getMessage().contains("Rate limited")) {
                return ResponseEntity.status(429).build(); 
            }
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Create a new employee
     * POST /api/v1/employee
     */
    @Override
    public ResponseEntity<Employee> createEmployee(@Valid EmployeeInput employeeInput) {
        log.info("Received request to create employee: {}", 
            employeeInput != null ? employeeInput.getName() : "null");
        
        try {
            // Validate input
            if (employeeInput == null) {
                log.warn("Null employee input provided");
                return ResponseEntity.badRequest().build();
            }
            
            Employee createdEmployee = employeeService.createEmployee(employeeInput);
            log.info("Successfully created employee: {} with ID: {}", 
                createdEmployee.getName(), createdEmployee.getId());
            return ResponseEntity.ok(createdEmployee);
            
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Rate limited")) {
                log.warn("Rate limited when creating employee: {}", 
                    employeeInput != null ? employeeInput.getName() : "unknown");
                return ResponseEntity.status(429).build();
            }
            if (e.getMessage().contains("Invalid employee data")) {
                log.warn("Invalid employee data provided: {}", 
                    employeeInput != null ? employeeInput.getName() : "unknown");
                return ResponseEntity.badRequest().build();
            }
            log.error("Error creating employee: {}", 
                employeeInput != null ? employeeInput.getName() : "unknown", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Delete employee by ID
     * DELETE /api/v1/employee/{id}
     */
    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        log.info("Received request to delete employee by ID: '{}'", id);
        
        try {
            // Validate ID
            if (id == null || id.trim().isEmpty()) {
                log.warn("Empty or null employee ID provided for deletion");
                return ResponseEntity.badRequest().build();
            }
            
            String deletedEmployeeName = employeeService.deleteEmployeeById(id.trim());
            log.info("Successfully deleted employee: '{}' (ID: '{}')", deletedEmployeeName, id);
            return ResponseEntity.ok(deletedEmployeeName);
            
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                log.warn("Employee not found for deletion with ID: '{}'", id);
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage().contains("Rate limited")) {
                log.warn("Rate limited when deleting employee with ID: '{}'", id);
                return ResponseEntity.status(429).build();
            }
            log.error("Error deleting employee by ID: '{}'", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}