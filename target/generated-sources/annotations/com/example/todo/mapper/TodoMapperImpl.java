package com.example.todo.mapper;

import com.example.todo.domain.Todo;
import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-29T03:10:40-0800",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.9 (Microsoft)"
)
@Component
public class TodoMapperImpl implements TodoMapper {

    @Override
    public Todo toEntity(TodoRequest request) {
        if ( request == null ) {
            return null;
        }

        Todo todo = new Todo();

        todo.setTitle( request.getTitle() );
        todo.setDescription( request.getDescription() );
        todo.setDueDate( request.getDueDate() );
        todo.setPriority( request.getPriority() );
        if ( request.getCompleted() != null ) {
            todo.setCompleted( request.getCompleted() );
        }

        return todo;
    }

    @Override
    public void updateEntity(TodoRequest request, Todo entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getTitle() != null ) {
            entity.setTitle( request.getTitle() );
        }
        if ( request.getDescription() != null ) {
            entity.setDescription( request.getDescription() );
        }
        if ( request.getDueDate() != null ) {
            entity.setDueDate( request.getDueDate() );
        }
        if ( request.getPriority() != null ) {
            entity.setPriority( request.getPriority() );
        }
        if ( request.getCompleted() != null ) {
            entity.setCompleted( request.getCompleted() );
        }
    }

    @Override
    public TodoResponse toResponse(Todo entity) {
        if ( entity == null ) {
            return null;
        }

        TodoResponse todoResponse = new TodoResponse();

        todoResponse.setId( entity.getId() );
        todoResponse.setTitle( entity.getTitle() );
        todoResponse.setDescription( entity.getDescription() );
        todoResponse.setDueDate( entity.getDueDate() );
        todoResponse.setPriority( entity.getPriority() );
        todoResponse.setCompleted( entity.isCompleted() );
        todoResponse.setCreatedAt( entity.getCreatedAt() );
        todoResponse.setUpdatedAt( entity.getUpdatedAt() );

        return todoResponse;
    }
}
