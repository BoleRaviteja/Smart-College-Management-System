package com.college;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
public class CollegeController {
    private final RestTemplate rest = new RestTemplate();

    @Value("${node.api.url}")
    private String nodeUrl;

    @Value("${internal.service.secret:development-internal-service-secret}")
    private String internalSecret;

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "service", "spring-service");
    }

    @GetMapping("/api/faculty")
    public Object faculty() {
        return rest.getForObject(nodeUrl + "/api/shared/faculty", Object.class);
    }

    @GetMapping("/api/faculty/{id}")
    public ResponseEntity<Object> facultyOne(@PathVariable String id) {
        Object all = faculty();
        if (!(all instanceof List<?> list)) {
            return ResponseEntity.status(503).body(Map.of("error", "Data service unavailable"));
        }
        Object found = list.stream().filter(x -> x.toString().contains(id)).findFirst().orElse(null);
        return found == null
                ? ResponseEntity.status(404).body(Map.of("error", "Faculty not found"))
                : ResponseEntity.ok(found);
    }

    @PostMapping("/api/faculty")
    public ResponseEntity<Object> addFaculty(@RequestBody Map<String, Object> body) {
        if (!body.containsKey("name") || !body.containsKey("department") || !body.containsKey("email")
                || String.valueOf(body.get("email")).isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "name, department and email are required"));
        }
        HttpEntity<Map<String, Object>> requestEntity = sharedEntity(body);
        return rest.postForEntity(nodeUrl + "/api/shared/faculty", requestEntity, Object.class);
    }

    @PutMapping("/api/faculty/{id}")
    public ResponseEntity<Object> updateFaculty(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Object all = faculty();
        if (!(all instanceof List<?> list)) {
            return ResponseEntity.status(503).body(Map.of("error", "Data service unavailable"));
        }
        Object found = list.stream().filter(x -> x.toString().contains(id)).findFirst().orElse(null);
        if (found == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Faculty not found"));
        }
        HttpEntity<Map<String, Object>> requestEntity = sharedEntity(body);
        ResponseEntity<Object> response = rest.exchange(
                nodeUrl + "/api/shared/faculty/" + id,
                HttpMethod.PUT,
                requestEntity,
                Object.class);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @DeleteMapping("/api/faculty/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable String id) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Service-Key", internalSecret);
        ResponseEntity<Object> response = rest.exchange(nodeUrl + "/api/shared/faculty/" + id, HttpMethod.DELETE, new HttpEntity<>(headers), Object.class);
        return ResponseEntity.status(response.getStatusCode()).build();
    }

    @GetMapping("/api/departments")
    public Object departments() {
        return rest.getForObject(nodeUrl + "/api/shared/departments", Object.class);
    }

    @PostMapping("/api/departments")
    public ResponseEntity<Object> addDepartment(@RequestBody Map<String, Object> body) {
        if (!body.containsKey("name") || String.valueOf(body.get("name")).isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Department name is required"));
        }
        HttpEntity<Map<String, Object>> requestEntity = sharedEntity(body);
        return rest.postForEntity(nodeUrl + "/api/shared/departments", requestEntity, Object.class);
    }

    @GetMapping("/api/courses")
    public Object courses() {
        return rest.getForObject(nodeUrl + "/api/shared/courses", Object.class);
    }

    @GetMapping("/api/courses/{id}")
    public ResponseEntity<Object> courseOne(@PathVariable String id) {
        Object all = courses();
        if (!(all instanceof List<?> list)) {
            return ResponseEntity.status(503).body(Map.of("error", "Data service unavailable"));
        }
        Object found = list.stream().filter(x -> x.toString().contains(id)).findFirst().orElse(null);
        return found == null
                ? ResponseEntity.status(404).body(Map.of("error", "Course not found"))
                : ResponseEntity.ok(found);
    }

    @PostMapping("/api/courses")
    public ResponseEntity<Object> addCourse(@RequestBody Map<String, Object> body) {
        if (!body.containsKey("code") || !body.containsKey("name") || !body.containsKey("department")
                || !body.containsKey("credits") || String.valueOf(body.get("name")).isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "code, name, department and credits are required"));
        }
        HttpEntity<Map<String, Object>> requestEntity = sharedEntity(body);
        return rest.postForEntity(nodeUrl + "/api/shared/courses", requestEntity, Object.class);
    }

    @PutMapping("/api/courses/{id}")
    public ResponseEntity<Object> updateCourse(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Object all = courses();
        if (!(all instanceof List<?> list)) {
            return ResponseEntity.status(503).body(Map.of("error", "Data service unavailable"));
        }
        Object found = list.stream().filter(x -> x.toString().contains(id)).findFirst().orElse(null);
        if (found == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Course not found"));
        }
        HttpEntity<Map<String, Object>> requestEntity = sharedEntity(body);
        ResponseEntity<Object> response = rest.exchange(
                nodeUrl + "/api/shared/courses/" + id,
                HttpMethod.PUT,
                requestEntity,
                Object.class);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @DeleteMapping("/api/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable String id) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Service-Key", internalSecret);
        ResponseEntity<Object> response = rest.exchange(nodeUrl + "/api/shared/courses/" + id, HttpMethod.DELETE, new HttpEntity<>(headers), Object.class);
        return ResponseEntity.status(response.getStatusCode()).build();
    }

    private HttpEntity<Map<String, Object>> sharedEntity(Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Service-Key", internalSecret);
        return new HttpEntity<>(body, headers);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> error(Exception exception) {
        return ResponseEntity.status(500).body(Map.of("error", "Spring service error", "detail", exception.getMessage()));
    }
}