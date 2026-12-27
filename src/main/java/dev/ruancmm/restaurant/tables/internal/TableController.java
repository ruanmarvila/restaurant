package dev.ruancmm.restaurant.tables.internal;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/tables", produces = MediaType.APPLICATION_JSON_VALUE)
class TableController {

    private final TableService service;

    TableController(TableService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<TableResponse> create(@RequestBody @Valid TableRequest request) {
        TableResponse response = service.create(request);
        return ResponseEntity
                .created(URI.create("/tables/" + response.id()))
                .body(response);
    }

    @GetMapping
    List<TableResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    TableResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    TableResponse update(@PathVariable Long id, @RequestBody @Valid TableRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    TableResponse deactivate(@PathVariable Long id) {
        return service.deactivate(id);
    }

    @PatchMapping("/{id}/activate")
    TableResponse activate(@PathVariable Long id) {
        return service.activate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }
}