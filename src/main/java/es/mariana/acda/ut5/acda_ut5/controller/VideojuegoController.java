package es.mariana.acda.ut5.acda_ut5.controller;

import com.google.cloud.firestore.QueryDocumentSnapshot;
import es.mariana.acda.ut5.acda_ut5.model.entity.Mision;
import es.mariana.acda.ut5.acda_ut5.model.entity.Videojuego;
import es.mariana.acda.ut5.acda_ut5.model.service.VideojuegoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Controller
@RequestMapping("/api/videojuegos")
public class VideojuegoController {

    @Autowired
    private VideojuegoService videojuegoService;

    @PostMapping
    public ResponseEntity<String> crearVideojuego(@RequestBody Videojuego videojuego) throws ExecutionException, InterruptedException {
        try {
            String id = videojuegoService.crearVideojuego(videojuego);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Videojuego creado con ID: " + id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error de validación: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Videojuego> obtenerVideojuego(@PathVariable String id) throws ExecutionException, InterruptedException {
        Videojuego v = videojuegoService.obtenerVideojuego(id);
        return v != null
                ? ResponseEntity.ok(v)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    @GetMapping
    public ResponseEntity<List<Videojuego>> obtenerVideojuegos(@RequestParam(value = "startAt", required = false) String startAt, @RequestParam(value = "limit", required = false) Integer limit) throws ExecutionException, InterruptedException {

        List<Videojuego> lista = new ArrayList<>();

        if ((startAt == null || startAt.isEmpty()) && limit == null) {
            for (QueryDocumentSnapshot document : videojuegoService.obtenerTodosVideojuegos()) {
                lista.add(document.toObject(Videojuego.class));
            }
            return ResponseEntity.ok(lista);
        }

        for (QueryDocumentSnapshot document :
                videojuegoService.obtenerVideojuegosPaginados(startAt, limit)) {
            lista.add(document.toObject(Videojuego.class));
        }

        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizarVideojuego(@PathVariable String id, @RequestBody Videojuego videojuego) throws ExecutionException, InterruptedException {
        try {
            boolean actualizado = videojuegoService.actualizarVideojuego(id, videojuego);
            return actualizado
                    ? ResponseEntity.ok("Videojuego actualizado correctamente.")
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Videojuego no encontrado.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error de validación: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarVideojuego(@PathVariable String id) throws ExecutionException, InterruptedException {
        boolean eliminado = videojuegoService.eliminarVideojuego(id);
        return eliminado
                ? ResponseEntity.ok("Videojuego y sus misiones eliminados correctamente.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Videojuego no encontrado.");
    }

    @GetMapping("/plataforma/{plataforma}")
    public ResponseEntity<List<Videojuego>> obtenerPorPlataforma(@PathVariable String plataforma) throws ExecutionException, InterruptedException {

        List<Videojuego> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc :
                videojuegoService.obtenerVideojuegosPorPlataforma(plataforma)) {
            lista.add(doc.toObject(Videojuego.class));
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/filtro")
    public ResponseEntity<List<Videojuego>> filtrarPorCategoriaYPlataforma(@RequestParam String categoria, @RequestParam String plataforma) throws ExecutionException, InterruptedException {

        List<Videojuego> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc :
                videojuegoService.filtrarVideojuegosPorCategoriaYPlataforma(categoria, plataforma)) {
            lista.add(doc.toObject(Videojuego.class));
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/top/recientes/{x}")
    public ResponseEntity<List<Videojuego>> obtenerVideojuegosMasRecientes(@PathVariable int x) throws ExecutionException, InterruptedException {
        try {
            List<Videojuego> lista = new ArrayList<>();
            for (QueryDocumentSnapshot doc :
                    videojuegoService.obtenerVideojuegosMasRecientes(x)) {
                lista.add(doc.toObject(Videojuego.class));
            }
            return ResponseEntity.ok(lista);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{id}/misiones")
    public ResponseEntity<List<Mision>> listarMisiones(@PathVariable String id) throws ExecutionException, InterruptedException {

        Iterable<QueryDocumentSnapshot> docs = videojuegoService.obtenerMisiones(id);

        if (docs == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        List<Mision> misiones = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            misiones.add(doc.toObject(Mision.class));
        }
        return ResponseEntity.ok(misiones);
    }

    @PostMapping("/{id}/misiones")
    public ResponseEntity<String> agregarMision(@PathVariable String id, @RequestBody Mision mision) throws ExecutionException, InterruptedException {
        try {
            String misionId = videojuegoService.agregarMision(id, mision);
            if (misionId == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Videojuego no encontrado.");
            }
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Misión creada con ID: " + misionId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error de validación: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/misiones/{misionId}")
    public ResponseEntity<String> actualizarMision(@PathVariable String id, @PathVariable String misionId, @RequestBody Mision mision) throws ExecutionException, InterruptedException {
        try {
            boolean actualizada = videojuegoService.actualizarMision(id, misionId, mision);
            return actualizada
                    ? ResponseEntity.ok("Misión actualizada correctamente.")
                    : ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Videojuego o misión no encontrados.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error de validación: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}/misiones/{misionId}")
    public ResponseEntity<String> eliminarMision(@PathVariable String id, @PathVariable String misionId) throws ExecutionException, InterruptedException {
        boolean eliminada = videojuegoService.eliminarMision(id, misionId);
        return eliminada
                ? ResponseEntity.ok("Misión eliminada correctamente.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Videojuego o misión no encontrados.");
    }

    @GetMapping("/{id}/misiones/experiencia/{minExp}")
    public ResponseEntity<List<Mision>> obtenerMisionesPorExperiencia(@PathVariable String id, @PathVariable int minExp) throws ExecutionException, InterruptedException {

        Iterable<QueryDocumentSnapshot> docs =
                videojuegoService.obtenerMisionesPorExperiencia(id, minExp);

        if (docs == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // videojuego no existe
        }

        List<Mision> misiones = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            misiones.add(doc.toObject(Mision.class));
        }

        return ResponseEntity.ok(misiones);
    }

    @GetMapping("/{id}/misiones/dificultad/{dificultad}")
    public ResponseEntity<List<Mision>> obtenerMisionesPorDificultad(@PathVariable String id, @PathVariable String dificultad) throws ExecutionException, InterruptedException {

        Iterable<QueryDocumentSnapshot> docs =
                videojuegoService.obtenerMisionesPorDificultad(id, dificultad);

        if (docs == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        List<Mision> misiones = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            misiones.add(doc.toObject(Mision.class));
        }

        return ResponseEntity.ok(misiones);
    }

    @GetMapping("/{id}/misiones/ordenadas/duracion")
    public ResponseEntity<List<Mision>> obtenerMisionesOrdenadasPorDuracion(@PathVariable String id) throws ExecutionException, InterruptedException {

        Iterable<QueryDocumentSnapshot> docs =
                videojuegoService.obtenerMisionesOrdenadasPorDuracion(id);

        if (docs == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        List<Mision> misiones = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            misiones.add(doc.toObject(Mision.class));
        }

        return ResponseEntity.ok(misiones);
    }

}

