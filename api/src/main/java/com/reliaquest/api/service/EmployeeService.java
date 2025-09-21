package com.reliaquest.api.service;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.Employee;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {
    
    private final RestTemplate restTemplate;
    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees from Mock API");
        
        try {
            // Make HTTP GET request to the Mock API
            ResponseEntity<ApiResponse<List<Employee>>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {}
            );
            
            log.info("Successfully fetched {} employees", 
                response.getBody() != null && response.getBody().getData() != null 
                ? response.getBody().getData().size() : 0);
            
            return response.getBody() != null ? response.getBody().getData() : List.of();
            
        } catch (Exception e) {
            log.error("Error fetching employees from Mock API", e);
            if (e.getMessage().contains("429") || e.getMessage().contains("Too Many Requests")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            throw new RuntimeException("Failed to fetch employees", e);
        }
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        log.info("Searching employees with name containing: '{}'", searchString);
        
        try {
            // Get all employees first
            List<Employee> allEmployees = getAllEmployees();
            
            // Filter employees whose names contain the search string
            List<Employee> filteredEmployees = allEmployees.stream()
                .peek(employee -> log.debug("Checking employee: {}", employee.getName()))
                .filter(employee -> employee.getName() != null && 
                        employee.getName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());
            
            log.info("Found {} employees matching search term '{}'", 
                filteredEmployees.size(), searchString);
            
            return filteredEmployees;
            
        } catch (Exception e) {
            log.error("Error searching employees by name: '{}'", searchString, e);
            // Note: This method calls getAllEmployees() which already handles HTTP exceptions
            if (e.getMessage().contains("Rate limited")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            throw new RuntimeException("Failed to search employees", e);
        }
    }
    
    /**
     * Get a single employee by ID from the Mock API
     * @param id The employee ID to search for
     * @return Employee if found
     * @throws RuntimeException if employee not found or error occurs
     */
    public Employee getEmployeeById(String id) {
        log.info("Fetching employee with ID: '{}'", id);
        
        try {
            // request to the Mock API with employee ID
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                BASE_URL + "/" + id,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<Employee>>() {}
            );
            
            if (response.getBody() != null && response.getBody().getData() != null) {
                Employee employee = response.getBody().getData();
                log.info("Successfully found employee: {} (ID: {})", employee.getName(), id);
                return employee;
            } else {
                log.warn("Employee with ID '{}' not found - empty response", id);
                throw new RuntimeException("Employee not found with ID: " + id);
            }
            
        } catch (Exception e) {
            log.error("Error fetching employee with ID: '{}'", id, e);
            if (e.getMessage().contains("404") || e.getMessage().contains("Not Found")) {
                throw new RuntimeException("Employee not found with ID: " + id, e);
            }
            if (e.getMessage().contains("429") || e.getMessage().contains("Too Many Requests")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            throw new RuntimeException("Failed to fetch employee", e);
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        log.info("Fetching highest salary among employees");
        try {
            List<Employee> allEmployees = getAllEmployees();
            
            if (allEmployees.isEmpty()) {
                log.warn("No employees found to calculate highest salary");
                return 0;
            }
            
            Integer highestSalary = allEmployees.stream()
                    .filter(employee -> employee.getSalary() != null)
                    .mapToInt(Employee::getSalary)
                    .max()
                    .orElse(0);
                    
            log.info("Highest salary found: {}", highestSalary);
            return highestSalary;
            
        } catch (Exception e) {
            log.error("Error fetching highest salary", e);
            if (e.getMessage().contains("Rate limited")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            throw new RuntimeException("Failed to fetch highest salary", e);
        }
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employee names");
        
        try {
            List<Employee> allEmployees = getAllEmployees();
            
            if (allEmployees.isEmpty()) {
                log.warn("No employees found to get top earners");
                return List.of();
            }
            
            List<String> topTenNames = allEmployees.stream()
                    .filter(employee -> employee.getSalary() != null && employee.getName() != null)
                    .sorted((e1, e2) -> Integer.compare(e2.getSalary(), e1.getSalary())) 
                    .limit(10) 
                    .map(Employee::getName) 
                    .collect(Collectors.toList());
                    
            log.info("Found top {} highest earning employees", topTenNames.size());
            return topTenNames;
            
        } catch (Exception e) {
            log.error("Error fetching top 10 highest earning employee names", e);
            if (e.getMessage().contains("Rate limited")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            throw new RuntimeException("Failed to fetch top 10 highest earning employee names", e);
        }
    }
    
    public Employee createEmployee(com.reliaquest.api.model.EmployeeInput employeeInput) {
        log.info("Creating new employee: {}", employeeInput.getName());
        
        try {
            Map<String, Object> requestBody = Map.of(
                "name", employeeInput.getName(),
                "salary", employeeInput.getSalary(),
                "age", employeeInput.getAge(),
                "title", employeeInput.getTitle()
            );
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody);
            
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<ApiResponse<Employee>>() {}
            );
            
            if (response.getBody() != null && response.getBody().getData() != null) {
                Employee createdEmployee = response.getBody().getData();
                log.info("Successfully created employee: {} with ID: {}", 
                    createdEmployee.getName(), createdEmployee.getId());
                return createdEmployee;
            } else {
                log.error("Empty response when creating employee: {}", employeeInput.getName());
                throw new RuntimeException("Failed to create employee - empty response");
            }
            
        } catch (Exception e) {
            log.error("Error creating employee: {}", employeeInput.getName(), e);
            if (e.getMessage().contains("429") || e.getMessage().contains("Too Many Requests")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            if (e.getMessage().contains("400") || e.getMessage().contains("Bad Request")) {
                throw new RuntimeException("Invalid employee data provided", e);
            }
            throw new RuntimeException("Failed to create employee", e);
        }
    }

    public String deleteEmployeeById(String id) {
        log.info("Deleting employee with ID: '{}'", id);
        
        try {
            // First, get the employee to retrieve their name
            Employee employee = getEmployeeById(id);
            String employeeName = employee.getName();
            
            log.info("Found employee to delete: '{}' (ID: '{}')", employeeName, id);
            
            // Create request body for Mock API delete (expects employee name)
            Map<String, Object> requestBody = Map.of("name", employeeName);
            
            // Create HTTP entity with request body
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody);
            
            // Make HTTP DELETE request to the Mock API (DELETE with body, not path param)
            ResponseEntity<ApiResponse<Boolean>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.DELETE,
                request,
                new ParameterizedTypeReference<ApiResponse<Boolean>>() {}
            );
            
            if (response.getBody() != null && Boolean.TRUE.equals(response.getBody().getData())) {
                log.info("Successfully deleted employee: '{}' (ID: '{}')", employeeName, id);
                return employeeName;
            } else {
                log.error("Failed to delete employee: '{}' (ID: '{}') - Mock API returned false", employeeName, id);
                throw new RuntimeException("Failed to delete employee - operation returned false");
            }
            
        } catch (Exception e) {
            log.error("Error deleting employee with ID: '{}'", id, e);
            if (e.getMessage().contains("not found")) {
                throw new RuntimeException("Employee not found with ID: " + id, e);
            }
            if (e.getMessage().contains("429") || e.getMessage().contains("Too Many Requests")) {
                throw new RuntimeException("Rate limited by Mock API - please try again later", e);
            }
            throw new RuntimeException("Failed to delete employee", e);
        }
    }
}