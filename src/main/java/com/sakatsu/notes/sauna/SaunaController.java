package com.sakatsu.notes.sauna;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/saunas")
public class SaunaController {

    private final SaunaService saunaService;

    public SaunaController(SaunaService saunaService) {
        this.saunaService = saunaService;
    }

    @GetMapping
    public List<SaunaResponse> list() {
        return saunaService.findAll();
    }

    @GetMapping("/{id}")
    public SaunaResponse get(@PathVariable Long id) {
        return saunaService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaunaResponse create(@Valid @RequestBody SaunaRequest req) {
        return saunaService.create(req);
    }

    @PutMapping("/{id}")
    public SaunaResponse update(@PathVariable Long id, @Valid @RequestBody SaunaRequest req) {
        return saunaService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        saunaService.delete(id);
    }
}
