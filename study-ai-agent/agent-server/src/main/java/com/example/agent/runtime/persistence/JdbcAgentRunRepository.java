package com.example.agent.runtime.persistence;

import com.example.agent.runtime.AgentRunRecord;
import com.example.agent.runtime.AgentRunRepository;
import com.example.agent.runtime.AgentStepRecord;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcAgentRunRepository implements AgentRunRepository {

    private static final RowMapper<AgentRunRecord> RUN_MAPPER = (rs, rowNum) -> new AgentRunRecord(
            rs.getString("run_id"),
            rs.getString("conversation_id"),
            rs.getString("tenant_id"),
            rs.getString("user_id"),
            rs.getString("user_input"),
            rs.getString("answer"),
            rs.getString("status"),
            rs.getString("stop_reason"),
            rs.getString("prompt_version"),
            rs.getString("model"),
            rs.getInt("input_tokens"),
            rs.getInt("output_tokens"),
            toInstant(rs.getTimestamp("started_at")),
            toInstant(rs.getTimestamp("finished_at")));

    private static final RowMapper<AgentStepRecord> STEP_MAPPER = (rs, rowNum) -> new AgentStepRecord(
            rs.getString("step_id"),
            rs.getString("run_id"),
            rs.getInt("seq"),
            rs.getString("step_type"),
            rs.getString("name"),
            rs.getString("status"),
            rs.getString("detail"),
            rs.getLong("duration_ms"),
            toInstant(rs.getTimestamp("created_at")));

    private final JdbcTemplate jdbcTemplate;

    public JdbcAgentRunRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void insertRun(AgentRunRecord record) {
        jdbcTemplate.update("""
                        insert into agent_run (run_id, conversation_id, tenant_id, user_id, user_input, answer,
                                               status, stop_reason, prompt_version, model, input_tokens, output_tokens,
                                               started_at, finished_at)
                        values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                record.runId(), record.conversationId(), record.tenantId(), record.userId(), record.userInput(),
                record.answer(), record.status(), record.stopReason(), record.promptVersion(), record.model(),
                record.inputTokens(), record.outputTokens(), Timestamp.from(record.startedAt()),
                record.finishedAt() == null ? null : Timestamp.from(record.finishedAt()));
    }

    @Override
    public void finishRun(String runId, String status, String stopReason, String answer,
                          int inputTokens, int outputTokens, Instant finishedAt) {
        jdbcTemplate.update("""
                        update agent_run
                           set status = ?, stop_reason = ?, answer = ?, input_tokens = ?, output_tokens = ?, finished_at = ?
                         where run_id = ?
                        """,
                status, stopReason, answer, inputTokens, outputTokens, Timestamp.from(finishedAt), runId);
    }

    @Override
    public void insertStep(AgentStepRecord step) {
        jdbcTemplate.update("""
                        insert into agent_step (step_id, run_id, seq, step_type, name, status, detail, duration_ms, created_at)
                        values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                step.stepId(), step.runId(), step.seq(), step.stepType(), step.name(), step.status(),
                step.detail(), step.durationMs(), Timestamp.from(step.createdAt()));
    }

    @Override
    public int nextSeq(String runId) {
        Integer next = jdbcTemplate.queryForObject(
                "select coalesce(max(seq), 0) + 1 from agent_step where run_id = ?", Integer.class, runId);
        return next == null ? 1 : next;
    }

    @Override
    public Optional<AgentRunRecord> findRun(String runId) {
        List<AgentRunRecord> rows = jdbcTemplate.query(
                "select * from agent_run where run_id = ?", RUN_MAPPER, runId);
        return rows.stream().findFirst();
    }

    @Override
    public List<AgentStepRecord> findSteps(String runId) {
        return jdbcTemplate.query(
                "select * from agent_step where run_id = ? order by seq", STEP_MAPPER, runId);
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
