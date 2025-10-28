package com.mustapha.todo_app.repository;

import com.mustapha.todo_app.model.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    /**
     * Find all todos by completion status
     *
     * Method naming convention:
     * findBy + FieldName = Spring generates SQL automatically
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE completed = ?
     *
     * @param completed - true for completed, false for pending
     * @return List of todos matching the status
     */
    List<Todo> findByCompleted(Boolean completed);


    List<Todo> findByPriority(Todo.Priority priority);

    /**
     * Find todos by title containing keyword (case-insensitive search)
     *
     * Containing = LIKE %keyword%
     * IgnoreCase = Case-insensitive search
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE LOWER(title) LIKE LOWER(?keyword%)
     *
     * @param keyword - Search term
     * @return List of todos with matching titles
     */~~
    List<Todo> findByTitleContainingIgnoreCase(String keyword);

    /**
     * Find todos due before a specific date
     *
     * LessThan = < in SQL
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE due_date < ?
     *
     * @param date - Deadline date
     * @return List of todos due before this date
     */
    List<Todo> findByDueDateLessThan(LocalDateTime date);

    /**
     * Find todos due between two dates
     *
     * Between = BETWEEN ? AND ? in SQL
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE due_date BETWEEN ? AND ?
     *
     * @param startDate - Start of date range
     * @param endDate - End of date range
     * @return List of todos due in this range
     */
    List<Todo> findByDueDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find incomplete todos with high priority
     *
     * Multiple conditions with AND
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE completed = false AND priority = 'HIGH'
     *
     * @return List of high-priority pending todos
     */
    List<Todo> findByCompletedFalseAndPriority(Todo.Priority priority);

    /**
     * Custom JPQL query to find overdue incomplete todos
     *
     * @Query - Allows writing custom JPQL queries
     * JPQL uses entity names and fields, not table/column names
     * :currentDate - Named parameter
     *
     * @param currentDate - Current date/time to compare
     * @return List of overdue todos
     */
    @Query("SELECT t FROM Todo t WHERE t.completed = false AND t.dueDate < :currentDate")
    List<Todo> findOverdueTodos(@Param("currentDate") LocalDateTime currentDate);

    /**
     * Custom query to count todos by completion status
     *
     * Native SQL query (uses actual database table/column names)
     * nativeQuery = true - Indicates this is raw SQL, not JPQL
     *
     * @param completed - Status to count
     * @return Count of todos
     */
    @Query(value = "SELECT COUNT(*) FROM todos WHERE completed = :completed", nativeQuery = true)
    long countByCompletedStatus(@Param("completed") Boolean completed);

    /**
     * Find todos ordered by creation date (newest first)
     *
     * OrderBy + FieldName + Direction (Desc/Asc)
     *
     * Generated SQL:
     * SELECT * FROM todos ORDER BY created_at DESC
     *
     * @return List of todos ordered by creation date
     */
    List<Todo> findAllByOrderByCreatedAtDesc();
}