package com.adiuvare.controller;

import com.adiuvare.model.Categoria;
import com.adiuvare.repository.CategoriaRepository;
import com.adiuvare.repository.EventoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173"})
public class CategoriaController {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EventoRepository eventoRepository;


    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Integer id) {
        return categoriaRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Categoria categoria) {
        if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Esta categoría ya existe"));
        }
        return ResponseEntity.ok(categoriaRepository.save(categoria));
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody Categoria categoriaActualizada) {
        return categoriaRepository.findById(id).map(categoria -> {

            if (!categoria.getNombre().equalsIgnoreCase(categoriaActualizada.getNombre()) &&
                    categoriaRepository.existsByNombreIgnoreCase(categoriaActualizada.getNombre())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Ya existe otra categoría con ese nombre"));
            }
            categoria.setNombre(categoriaActualizada.getNombre());
            return ResponseEntity.ok(categoriaRepository.save(categoria));
        }).orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {

        if (eventoRepository.existsByCategoria_IdCategoria(id)) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se puede eliminar porque tiene eventos asociados"));
        }
        if (!categoriaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        categoriaRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("mensaje", "Categoría eliminada correctamente"));
    }
}