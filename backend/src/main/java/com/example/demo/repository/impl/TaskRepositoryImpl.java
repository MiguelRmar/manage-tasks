package com.example.demo.repository.impl;

import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.stereotype.Repository;

import java.sql.CallableStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TaskRepositoryImpl implements TaskRepository {

        private final JdbcTemplate jdbcTemplate;
        private final SimpleJdbcCall createTaskCall;
        private final SimpleJdbcCall updateTaskCall;
        private final SimpleJdbcCall deleteTaskCall;

        public TaskRepositoryImpl(JdbcTemplate jdbcTemplate) {
                this.jdbcTemplate = jdbcTemplate;
                this.createTaskCall = new SimpleJdbcCall(jdbcTemplate)
                                .withSchemaName("SYSMAN")
                                .withCatalogName("TASK_PKG")
                                .withProcedureName("CREATE_TASK")
                                .declareParameters(
                                                new SqlParameter("p_title", java.sql.Types.VARCHAR),
                                                new SqlParameter("p_description", java.sql.Types.VARCHAR),
                                                new SqlOutParameter("p_task_id", java.sql.Types.NUMERIC));

                this.updateTaskCall = new SimpleJdbcCall(jdbcTemplate)
                                .withSchemaName("SYSMAN")
                                .withCatalogName("TASK_PKG")
                                .withProcedureName("UPDATE_TASK");

                this.deleteTaskCall = new SimpleJdbcCall(jdbcTemplate)
                                .withSchemaName("SYSMAN")
                                .withCatalogName("TASK_PKG")
                                .withProcedureName("DELETE_TASK");
        }

        private final RowMapper<Task> taskRowMapper = (rs, rowNum) -> Task.builder()
                        .id(rs.getLong("TASK_ID"))
                        .title(rs.getString("TITLE"))
                        .description(rs.getString("DESCRIPTION"))
                        .completed(rs.getInt("COMPLETED") == 1)
                        .createdAt(rs.getTimestamp("CREATED_AT").toLocalDateTime())
                        .updatedAt(rs.getTimestamp("UPDATED_AT") != null
                                        ? rs.getTimestamp("UPDATED_AT").toLocalDateTime()
                                        : null)
                        .build();

        @Override
        public Task save(Task task) {
                MapSqlParameterSource in = new MapSqlParameterSource()
                                .addValue("p_title", task.getTitle())
                                .addValue("p_description", task.getDescription());

                Map<String, Object> out = createTaskCall.execute(in);
                Number taskId = (Number) out.get("P_TASK_ID");
                if (taskId == null) {
                        taskId = (Number) out.get("p_task_id");
                }
                task.setId(taskId.longValue());

                // Fetch the created task to return full object (dates, etc)
                // Ideally SP would return all fields, but we'll fetch for consistency
                return findById(task.getId()).orElse(task);
        }

        @Override
        public Optional<Task> findById(Long id) {
                return jdbcTemplate.execute((ConnectionCallback<Optional<Task>>) con -> {
                        try (CallableStatement cs = con.prepareCall("{ ? = call TASK_PKG.GET_TASK_BY_ID(?) }")) {
                                cs.registerOutParameter(1, -10); // OracleTypes.CURSOR
                                cs.setLong(2, id);
                                cs.execute();
                                try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                                        if (rs.next()) {
                                                return Optional.of(taskRowMapper.mapRow(rs, 0));
                                        }
                                        return Optional.empty();
                                }
                        }
                });
        }

        @Override
        public List<Task> findAll() {
                return jdbcTemplate.execute((ConnectionCallback<List<Task>>) con -> {
                        try (CallableStatement cs = con.prepareCall("{ ? = call TASK_PKG.GET_ALL_TASKS() }")) {
                                cs.registerOutParameter(1, -10); // OracleTypes.CURSOR
                                cs.execute();
                                try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                                        List<Task> tasks = new ArrayList<>();
                                        int rowNum = 0;
                                        while (rs.next()) {
                                                tasks.add(taskRowMapper.mapRow(rs, rowNum++));
                                        }
                                        return tasks;
                                }
                        }
                });
        }

        @Override
        public List<Task> findTasks(String title, Boolean completed, int page, int size) {
                return jdbcTemplate.execute((ConnectionCallback<List<Task>>) con -> {
                        try (CallableStatement cs = con
                                        .prepareCall("{ ? = call TASK_PKG.GET_TASKS_FILTERED(?, ?, ?, ?) }")) {
                                cs.registerOutParameter(1, -10); // OracleTypes.CURSOR
                                cs.setString(2, title);
                                if (completed != null) {
                                        cs.setInt(3, completed ? 1 : 0);
                                } else {
                                        cs.setNull(3, java.sql.Types.INTEGER);
                                }
                                cs.setInt(4, page * size); // Offset
                                cs.setInt(5, size); // Limit

                                cs.execute();
                                try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                                        List<Task> tasks = new ArrayList<>();
                                        int rowNum = 0;
                                        while (rs.next()) {
                                                tasks.add(taskRowMapper.mapRow(rs, rowNum++));
                                        }
                                        return tasks;
                                }
                        }
                });
        }

        @Override
        public long count(String title, Boolean completed) {
                return jdbcTemplate.execute((ConnectionCallback<Long>) con -> {
                        try (CallableStatement cs = con
                                        .prepareCall("{ ? = call TASK_PKG.COUNT_TASKS_FILTERED(?, ?) }")) {
                                cs.registerOutParameter(1, java.sql.Types.NUMERIC);
                                cs.setString(2, title);
                                if (completed != null) {
                                        cs.setInt(3, completed ? 1 : 0);
                                } else {
                                        cs.setNull(3, java.sql.Types.INTEGER);
                                }

                                cs.execute();
                                return cs.getLong(1);
                        }
                });
        }

        @Override
        public List<Task> findPaged(int page, int size) {
                return findTasks(null, null, page, size);
        }

        @Override
        public List<Task> findByTitle(String title, int page, int size) {
                return findTasks(title, null, page, size);
        }

        @Override
        public long count() {
                return count(null, null);
        }

        @Override
        public Task update(Task task) {
                MapSqlParameterSource in = new MapSqlParameterSource()
                                .addValue("p_task_id", task.getId())
                                .addValue("p_title", task.getTitle())
                                .addValue("p_description", task.getDescription())
                                .addValue("p_completed", task.isCompleted() ? 1 : 0);

                updateTaskCall.execute(in);
                return findById(task.getId()).orElse(task);
        }

        @Override
        public void deleteById(Long id) {
                MapSqlParameterSource in = new MapSqlParameterSource()
                                .addValue("p_task_id", id);
                deleteTaskCall.execute(in);
        }
}
