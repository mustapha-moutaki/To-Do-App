package com.mustapha.todo_app;

import com.mustapha.todo_app.dto.TodoCreateDTO;
import com.mustapha.todo_app.dto.TodoDTO;
import com.mustapha.todo_app.exception.ResourceNotFoundException;
import com.mustapha.todo_app.mapper.TodoMapper;
import com.mustapha.todo_app.model.Todo;
import com.mustapha.todo_app.repository.TodoRepository;
import com.mustapha.todo_app.service.impl.TodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TodoService
 *
 * @ExtendWith(MockitoExtension.class) - Enables Mockito annotations
 *
 * Mockito = Mocking framework
 * - Creates fake objects (mocks)
 * - Controls their behavior
 * - Verifies interactions
 *
 * Why mock?
 * - Test service in isolation
 * - Don't need real database
 * - Fast execution
 * - Predictable behavior
 */
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    /**
     * @Mock - Creates mock object
     * - Fake implementation
     * - No real database calls
     */
    @Mock
    private TodoRepository todoRepository;

    @Mock
    private TodoMapper todoMapper;

    /**
     * @InjectMocks - Creates real object with mocked dependencies
     * - Real TodoServiceImpl
     * - Injected with mock repository and mapper
     */
    @InjectMocks
    private TodoServiceImpl todoService;

    private Todo todo;
    private TodoDTO todoDTO;
    private TodoCreateDTO createDTO;

    /**
     * @BeforeEach - Runs before each test method
     *
     * Setup test data here
     * Fresh data for each test (isolation)
     */
    @BeforeEach
    void setUp() {
        // Create test todo entity
        todo = new Todo();
        todo.setId(1L);
        todo.setTitle("Test Todo");
        todo.setDescription("Test Description");
        todo.setCompleted(false);
        todo.setPriority(Todo.Priority.HIGH);

        // Create test DTO
        todoDTO = new TodoDTO();
        todoDTO.setId(1L);
        todoDTO.setTitle("Test Todo");
        todoDTO.setDescription("Test Description");
        todoDTO.setCompleted(false);
        todoDTO.setPriority(Todo.Priority.HIGH);

        // Create test create DTO
        createDTO = new TodoCreateDTO();
        createDTO.setTitle("Test Todo");
        createDTO.setDescription("Test Description");
        createDTO.setPriority(Todo.Priority.HIGH);
    }

    /**
     * Test: Create todo successfully
     *
     * @Test - Marks this as a test method
     *
     * Test structure (AAA pattern):
     * 1. Arrange - Set up test data and mocks
     * 2. Act - Execute method being tested
     * 3. Assert - Verify results
     */
    @Test
    void testCreateTodo_Success() {
        // Arrange
        // when().thenReturn() - Define mock behavior
        when(todoMapper.toEntity(createDTO)).thenReturn(todo);
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);
        when(todoMapper.toDTO(todo)).thenReturn(todoDTO);

        // Act
        TodoDTO result = todoService.create(createDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Test Todo", result.getTitle());
        assertEquals(Todo.Priority.HIGH, result.getPriority());

        // Verify interactions
        verify(todoMapper).toEntity(createDTO);
        verify(todoRepository).save(any(Todo.class));
        verify(todoMapper).toDTO(todo);
    }

    /**
     * Test: Get todo by ID successfully
     */
    @Test
    void testGetById_Success() {
        // Arrange
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));
        when(todoMapper.toDTO(todo)).thenReturn(todoDTO);

        // Act
        TodoDTO result = todoService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Todo", result.getTitle());

        verify(todoRepository).findById(1L);
        verify(todoMapper).toDTO(todo);
    }

    /**
     * Test: Get todo by ID - Not found
     *
     * assertThrows - Verifies exception is thrown
     */
    @Test
    void testGetById_NotFound() {
        // Arrange
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            todoService.getById(999L);
        });

        verify(todoRepository).findById(999L);
        verify(todoMapper, never()).toDTO(any());  // Mapper should not be called
    }

    /**
     * Test: Update todo successfully
     */
    @Test
    void testUpdate_Success() {
        // Arrange
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);
        when(todoMapper.toDTO(todo)).thenReturn(todoDTO);

        TodoDTO updateDTO = new TodoDTO();
        updateDTO.setTitle("Updated Title");
        updateDTO.setCompleted(true);

        // Act
        TodoDTO result = todoService.update(1L, updateDTO);

        // Assert
        assertNotNull(result);
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(any(Todo.class));
    }

    /**
     * Test: Delete todo successfully
     */
    @Test
    void testDelete_Success() {
        // Arrange
        when(todoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(todoRepository).deleteById(1L);

        // Act
        todoService.delete(1L);

        // Assert
        verify(todoRepository).existsById(1L);
        verify(todoRepository).deleteById(1L);
    }

    /**
     * Test: Delete todo - Not found
     */
    @Test
    void testDelete_NotFound() {
        // Arrange
        when(todoRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            todoService.delete(999L);
        });

        verify(todoRepository).existsById(999L);
        verify(todoRepository, never()).deleteById(any());
    }

    /**
     * Test: Toggle completion status
     */
    @Test
    void testToggleComplete_Success() {
        // Arrange
        todo.setCompleted(false);
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);
        when(todoMapper.toDTO(todo)).thenReturn(todoDTO);

        // Act
        TodoDTO result = todoService.toggleComplete(1L);

        // Assert
        assertNotNull(result);
        assertTrue(todo.getCompleted());  // Should be toggled to true
        verify(todoRepository).save(todo);
    }
}