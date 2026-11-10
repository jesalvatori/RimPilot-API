package com.rimpilot.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Set;

/**
 * One-workspace persistence bridge for the current browser prototype.
 *
 * Safe for LOCAL development only: no customer data is exposed remotely and
 * every write uses an optimistic concurrency version to prevent lost updates.
 * Replace with authenticated normalized entities before production deployment.
 */
@RestController
@RequestMapping("/api/workspace")
public class WorkspaceController {
    private static final int MAX_BYTES = 2_000_000;
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public WorkspaceController(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public record SaveRequest(long expectedVersion, JsonNode workspace) {}

    private static void requireLocal(HttpServletRequest request) {
        String address = request.getRemoteAddr();
        if (!Set.of("127.0.0.1", "::1", "0:0:0:0:0:0:0:1").contains(address)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Workspace access is limited to localhost");
        }
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> get(HttpServletRequest request) {
        requireLocal(request);
        var rows = jdbc.queryForList(
            "SELECT version, payload::text AS payload FROM workspace_snapshots WHERE id=1");
        if (rows.isEmpty()) return ResponseEntity.noContent().build();
        Map<String,Object> row = rows.get(0);
        return ResponseEntity.ok("{\"version\":" + row.get("version") +
            ",\"workspace\":" + row.get("payload") + "}");
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public Map<String,Long> put(@RequestBody SaveRequest input, HttpServletRequest request) {
        requireLocal(request);
        if (input == null || input.workspace() == null || input.expectedVersion() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing workspace or version");
        }
        JsonNode data = input.workspace();
        for (String key : new String[]{"customers","inquiries","quotes","orders","products"}) {
            if (!data.has(key) || !data.path(key).isArray()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid workspace collection: " + key);
            }
            if (data.path(key).size() > 10000) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workspace limit exceeded");
            }
        }
        String json;
        try { json = mapper.writeValueAsString(data); }
        catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid workspace JSON");
        }
        if (json.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Workspace exceeds 2MB");
        }

        if (input.expectedVersion() == 0) {
            int inserted = jdbc.update("""
                INSERT INTO workspace_snapshots(id,version,payload)
                VALUES(1,1,CAST(? AS jsonb)) ON CONFLICT (id) DO NOTHING
                """, json);
            if (inserted == 1) return Map.of("version", 1L);
        } else {
            int updated = jdbc.update("""
                UPDATE workspace_snapshots SET version=version+1,
                payload=CAST(? AS jsonb), updated_at=CURRENT_TIMESTAMP
                WHERE id=1 AND version=?
                """, json, input.expectedVersion());
            if (updated == 1) return Map.of("version", input.expectedVersion()+1);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT,
            "Workspace was updated elsewhere. Reload before saving changes.");
    }
}
