package com.adiuvare.controller;

import com.adiuvare.model.Usuario;
import com.adiuvare.repository.EventoRepository;
import com.adiuvare.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4173"})
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @GetMapping
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Integer id) {
        return usuarioRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Usuario datos) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Usuario usuario = usuarioOpt.get();


        if (datos.getCorreo() != null && !datos.getCorreo().equals(usuario.getCorreo())) {
            if (usuarioRepository.existsByCorreo(datos.getCorreo())) {
                return ResponseEntity.badRequest().body(Map.of("error", "El correo ya está en uso"));
            }
            usuario.setCorreo(datos.getCorreo());
        }


        if (datos.getNombre() != null && !datos.getNombre().trim().isEmpty()) {
            usuario.setNombre(datos.getNombre());
        }


        if (datos.getContrasena() != null && !datos.getContrasena().trim().isEmpty()) {
            usuario.setContrasena(passwordEncoder.encode(datos.getContrasena()));
        }

        usuarioRepository.save(usuario);
        return ResponseEntity.ok(Map.of("mensaje", "Usuario actualizado", "usuario", usuario));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }


        if (eventoRepository.existsByAsociacion_IdUsuario(id)) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se puede eliminar el usuario porque tiene eventos asociados"));
        }

        usuarioRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("mensaje", "Usuario eliminado correctamente"));
    }


    @PutMapping("/{id}/foto")
    public ResponseEntity<?> actualizarFoto(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String base64Image = body.get("fotoPerfil");

        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Usuario usuario = usuarioOpt.get();
        usuario.setFotoPerfil(base64Image);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("mensaje", "Foto actualizada", "fotoPerfil", base64Image));
    }
}