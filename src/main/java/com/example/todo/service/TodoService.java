package com.example.todo.service;

import com.example.todo.domain.Priority;
import com.example.todo.domain.Todo;
import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.mapper.TodoMapper;
import com.example.todo.repository.TodoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
public class TodoService {
    private final TodoRepository repository;
    private final TodoMapper mapper;

    public TodoService(TodoRepository repository, TodoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public TodoResponse create(TodoRequest request) {
        Todo entity = mapper.toEntity(request);
        if (entity.getPriority() == null) entity.setPriority(Priority.MEDIUM);
        if (request.getCompleted() != null) entity.setCompleted(request.getCompleted());
        Todo saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TodoResponse get(Long id) {
        Todo entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Todo not found"));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public Page<TodoResponse> search(Boolean completed, Priority priority, LocalDate dueBefore, LocalDate dueAfter, String q, Pageable pageable) {
        Specification<Todo> spec = Specification.where(null);
        if (completed != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("completed"), completed));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (dueBefore != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("dueDate"), dueBefore));
        }
        if (dueAfter != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dueDate"), dueAfter));
        }
        if (q != null && !q.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), "%" + q.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("description")), "%" + q.toLowerCase() + "%")
            ));
        }
        return repository.findAll(spec, pageable).map(mapper::toResponse);
    }

    public TodoResponse update(Long id, TodoRequest request) {
        Todo entity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Todo not found"));
        mapper.updateEntity(request, entity);
        if (request.getCompleted() != null) entity.setCompleted(request.getCompleted());
        if (entity.getPriority() == null) entity.setPriority(Priority.MEDIUM);
        Todo saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new EntityNotFoundException("Todo not found");
        repository.deleteById(id);
    }
}
