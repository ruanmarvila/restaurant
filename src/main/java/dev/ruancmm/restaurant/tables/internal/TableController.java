package dev.ruancmm.restaurant.tables.internal;

import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/tables", produces = MediaType.APPLICATION_JSON_VALUE)
public class TableController {

    private final TableService service;

    public TableController(TableService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TableResponse> create(@Valid @RequestBody TableRequest request) {
        TableResponse response = service.create(request);
        return ResponseEntity
                .created(URI.create("/tables/" + response.id()))
                .body(response);
    }

    @GetMapping
    public List<TableResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TableResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }
}
