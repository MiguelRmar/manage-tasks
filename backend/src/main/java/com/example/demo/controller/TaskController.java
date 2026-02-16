package com.example.demo.controller;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/v1/tasks")
@Tag(name = "Tasks", description = "API for managing tasks")
@SecurityRequirement(name = "bearerAuth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class TaskController {

        private final TaskService taskService;

        @POST
        @Operation(summary = "Create a new task", description = "Creates a new task in the system and returns the created task with its ID", responses = {
                        @ApiResponse(responseCode = "201", description = "Task created successfully", content = @Content(schema = @Schema(implementation = TaskDto.class))),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized")
        })
        public Response createTask(@Valid TaskDto taskDto) {
                TaskDto createdTask = taskService.createTask(taskDto);
                return Response.status(Response.Status.CREATED).entity(createdTask).build();
        }

        @GET
        @Path("/{id}")
        @Operation(summary = "Get task by ID", description = "Returns a single task based on its unique ID", responses = {
                        @ApiResponse(responseCode = "200", description = "Task found", content = @Content(schema = @Schema(implementation = TaskDto.class))),
                        @ApiResponse(responseCode = "404", description = "Task not found"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized")
        })
        public Response getTaskById(
                        @Parameter(description = "ID of the task to retrieve", required = true) @PathParam("id") Long id) {
                TaskDto task = taskService.getTaskById(id);
                return Response.ok(task).build();
        }

        @GET
        @Operation(summary = "Get tasks with pagination and filtering", responses = {
                        @ApiResponse(responseCode = "200", description = "List of tasks retrieved successfully", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TaskDto.class)))),
                        @ApiResponse(responseCode = "401", description = "Unauthorized")
        })
        public Response getTasks(
                        @Parameter(description = "Filter tasks by title (partial match)") @QueryParam("title") String title,
                        @Parameter(description = "Filter tasks by completion status") @QueryParam("completed") Boolean completed,
                        @Parameter(description = "Page number (0-indexed)") @QueryParam("page") @DefaultValue("0") int page,
                        @Parameter(description = "Number of items per page") @QueryParam("size") @DefaultValue("10") int size) {
                List<TaskDto> tasks = taskService.getTasks(title, completed, page, size);
                long total = taskService.getTotalTasks(title, completed);
                return Response.ok(tasks)
                                .header("X-Total-Count", total)
                                .build();
        }

        @PUT
        @Path("/{id}")
        @Operation(summary = "Update an existing task", description = "Updates a task's information by its ID", responses = {
                        @ApiResponse(responseCode = "200", description = "Task updated successfully", content = @Content(schema = @Schema(implementation = TaskDto.class))),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "404", description = "Task not found"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized")
        })
        public Response updateTask(
                        @Parameter(description = "ID of the task to update", required = true) @PathParam("id") Long id,
                        @Valid TaskDto taskDto) {
                TaskDto updatedTask = taskService.updateTask(id, taskDto);
                return Response.ok(updatedTask).build();
        }

        @DELETE
        @Path("/{id}")
        @Operation(summary = "Delete a task", description = "Deletes a task from the system by its ID", responses = {
                        @ApiResponse(responseCode = "204", description = "Task deleted successfully"),
                        @ApiResponse(responseCode = "404", description = "Task not found"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized")
        })
        public Response deleteTask(
                        @Parameter(description = "ID of the task to delete", required = true) @PathParam("id") Long id) {
                taskService.deleteTask(id);
                return Response.noContent().build();
        }
}
