package com.reliaquest.api.service;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Service Unit Tests")
class EmployeeServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee testEmployee;
    private EmployeeInput testEmployeeInput;
    private ApiResponse<Employee> testApiResponse;
    private ApiResponse<List<Employee>> testApiListResponse;

    @BeforeEach
    void setUp() {
        // Create test employee
        testEmployee = new Employee();
        testEmployee.setId("test-id-123");
        testEmployee.setName("John Doe");
        testEmployee.setSalary(75000);
        testEmployee.setAge(30);
        testEmployee.setTitle("Software Engineer");
        testEmployee.setEmail("john.doe@company.com");

        // Create test employee input
        testEmployeeInput = new EmployeeInput();
        testEmployeeInput.setName("John Doe");
        testEmployeeInput.setSalary(75000);
        testEmployeeInput.setAge(30);
        testEmployeeInput.setTitle("Software Engineer");

        // Create test API responses
        testApiResponse = new ApiResponse<>();
        testApiResponse.setData(testEmployee);
        testApiResponse.setStatus("Successfully processed request.");

        testApiListResponse = new ApiResponse<>();
        testApiListResponse.setData(List.of(testEmployee));
        testApiListResponse.setStatus("Successfully processed request.");
    }

    @Test
    @DisplayName("Should successfully get all employees")
    void getAllEmployees_Success() {
        // Arrange
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
            new ResponseEntity<>(testApiListResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals(75000, result.get(0).getSalary());
        
        verify(restTemplate, times(1)).exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        );
    }

    @Test
    @DisplayName("Should handle rate limiting in getAllEmployees")
    void getAllEmployees_RateLimited() {
        // Arrange
        HttpClientErrorException rateLimitException = 
            new HttpClientErrorException(HttpStatus.TOO_MANY_REQUESTS, "Rate limited");
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenThrow(rateLimitException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> employeeService.getAllEmployees());
        
        assertTrue(exception.getMessage().contains("Rate limited by Mock API"));
    }

    @Test
    @DisplayName("Should successfully get employee by ID")
    void getEmployeeById_Success() {
        // Arrange
        String testId = "test-id-123";
        ResponseEntity<ApiResponse<Employee>> responseEntity = 
            new ResponseEntity<>(testApiResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee/" + testId),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        Employee result = employeeService.getEmployeeById(testId);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals(testId, result.getId());
        
        verify(restTemplate, times(1)).exchange(
            eq("http://localhost:8112/api/v1/employee/" + testId),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        );
    }

    @Test
    @DisplayName("Should handle employee not found by ID")
    void getEmployeeById_NotFound() {
        // Arrange
        String testId = "non-existent-id";
        HttpClientErrorException notFoundException = 
            new HttpClientErrorException(HttpStatus.NOT_FOUND, "Employee not found");
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenThrow(notFoundException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> employeeService.getEmployeeById(testId));
        
        assertTrue(exception.getMessage().contains("Employee not found with ID"));
    }

    @Test
    @DisplayName("Should successfully search employees by name")
    void getEmployeesByNameSearch_Success() {
        // Arrange
        String searchTerm = "John";
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
            new ResponseEntity<>(testApiListResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch(searchTerm);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().contains("John"));
    }

    @Test
    @DisplayName("Should return empty list when no employees match search")
    void getEmployeesByNameSearch_NoMatches() {
        // Arrange
        String searchTerm = "NonExistent";
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
            new ResponseEntity<>(testApiListResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch(searchTerm);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("Should successfully get highest salary")
    void getHighestSalaryOfEmployees_Success() {
        // Arrange
        Employee highSalaryEmployee = new Employee();
        highSalaryEmployee.setName("High Earner");
        highSalaryEmployee.setSalary(150000);
        
        ApiResponse<List<Employee>> listResponse = new ApiResponse<>();
        listResponse.setData(List.of(testEmployee, highSalaryEmployee));
        
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
            new ResponseEntity<>(listResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(150000, result);
    }

    @Test
    @DisplayName("Should return 0 when no employees exist for highest salary")
    void getHighestSalaryOfEmployees_NoEmployees() {
        // Arrange
        ApiResponse<List<Employee>> emptyResponse = new ApiResponse<>();
        emptyResponse.setData(List.of());
        
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
            new ResponseEntity<>(emptyResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        Integer result = employeeService.getHighestSalaryOfEmployees();

        // Assert
        assertEquals(0, result);
    }

    @Test
    @DisplayName("Should successfully get top 10 highest earning employee names")
    void getTopTenHighestEarningEmployeeNames_Success() {
        // Arrange
        Employee employee1 = new Employee();
        employee1.setName("High Earner 1");
        employee1.setSalary(150000);
        
        Employee employee2 = new Employee();
        employee2.setName("High Earner 2");
        employee2.setSalary(140000);
        
        ApiResponse<List<Employee>> listResponse = new ApiResponse<>();
        listResponse.setData(List.of(employee1, testEmployee, employee2));
        
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = 
            new ResponseEntity<>(listResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("High Earner 1", result.get(0)); // Highest salary first
        assertEquals("High Earner 2", result.get(1));
        assertEquals("John Doe", result.get(2));
    }

    @Test
    @DisplayName("Should successfully create employee")
    void createEmployee_Success() {
        // Arrange
        ResponseEntity<ApiResponse<Employee>> responseEntity = 
            new ResponseEntity<>(testApiResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        // Act
        Employee result = employeeService.createEmployee(testEmployeeInput);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals(75000, result.getSalary());
        
        verify(restTemplate, times(1)).exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        );
    }

    @Test
    @DisplayName("Should handle invalid data when creating employee")
    void createEmployee_InvalidData() {
        // Arrange
        HttpClientErrorException badRequestException = 
            new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Invalid data");
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenThrow(badRequestException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> employeeService.createEmployee(testEmployeeInput));
        
        assertTrue(exception.getMessage().contains("Invalid employee data provided"));
    }

    @Test
    @DisplayName("Should successfully delete employee by ID")
    void deleteEmployeeById_Success() {
        // Arrange
        String testId = "test-id-123";
        
        // Mock the getEmployeeById call
        ResponseEntity<ApiResponse<Employee>> getResponseEntity = 
            new ResponseEntity<>(testApiResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee/" + testId),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(getResponseEntity);

        // Mock the delete call
        ApiResponse<Boolean> deleteResponse = new ApiResponse<>();
        deleteResponse.setData(true);
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity = 
            new ResponseEntity<>(deleteResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.DELETE),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(deleteResponseEntity);

        // Act
        String result = employeeService.deleteEmployeeById(testId);

        // Assert
        assertEquals("John Doe", result);
        
        // Verify both calls were made
        verify(restTemplate, times(1)).exchange(
            eq("http://localhost:8112/api/v1/employee/" + testId),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        );
        
        verify(restTemplate, times(1)).exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.DELETE),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        );
    }

    @Test
    @DisplayName("Should handle employee not found when deleting")
    void deleteEmployeeById_EmployeeNotFound() {
        // Arrange
        String testId = "non-existent-id";
        HttpClientErrorException notFoundException = 
            new HttpClientErrorException(HttpStatus.NOT_FOUND, "Employee not found");
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee/" + testId),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenThrow(notFoundException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> employeeService.deleteEmployeeById(testId));
        
        assertTrue(exception.getMessage().contains("Employee not found with ID"));
    }

    @Test
    @DisplayName("Should handle delete operation failure")
    void deleteEmployeeById_DeleteFailed() {
        // Arrange
        String testId = "test-id-123";
        
        // Mock successful getEmployeeById
        ResponseEntity<ApiResponse<Employee>> getResponseEntity = 
            new ResponseEntity<>(testApiResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee/" + testId),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenReturn(getResponseEntity);

        // Mock failed delete (returns false)
        ApiResponse<Boolean> deleteResponse = new ApiResponse<>();
        deleteResponse.setData(false);
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity = 
            new ResponseEntity<>(deleteResponse, HttpStatus.OK);
        
        when(restTemplate.exchange(
            eq("http://localhost:8112/api/v1/employee"),
            eq(HttpMethod.DELETE),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(deleteResponseEntity);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> employeeService.deleteEmployeeById(testId));
        
        assertEquals("Failed to delete employee", exception.getMessage());
    }

    @Test
    @DisplayName("Should handle server error exceptions")
    void handleServerError() {
        // Arrange
        HttpServerErrorException serverException = 
            new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR, "Server error");
        
        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            isNull(),
            any(ParameterizedTypeReference.class)
        )).thenThrow(serverException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> employeeService.getAllEmployees());
        
        assertTrue(exception.getMessage().contains("Failed to fetch employees"));
    }
}