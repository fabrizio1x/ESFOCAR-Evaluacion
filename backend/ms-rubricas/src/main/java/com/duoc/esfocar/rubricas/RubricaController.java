package com.duoc.esfocar.rubricas;

import jakarta.validation.Valid;
import java.util.List;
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

@RestController
@RequestMapping("/api/rubricas")
public class RubricaController {

    private final RubricaService service;

    public RubricaController(RubricaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Rubrica> listar() {
        return service.listarActivas();
    }

    @GetMapping("/{id}")
    public Rubrica obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Rubrica crear(@Valid @RequestBody Rubrica rubrica) {
        return service.crear(rubrica);
    }

    @PutMapping("/{id}")
    public Rubrica actualizar(@PathVariable Long id, @Valid @RequestBody Rubrica rubrica) {
        return service.actualizar(id, rubrica);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
