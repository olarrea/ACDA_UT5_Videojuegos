package es.mariana.acda.ut5.acda_ut5.model.service;

import com.google.cloud.firestore.*;
import es.mariana.acda.ut5.acda_ut5.model.entity.Mision;
import es.mariana.acda.ut5.acda_ut5.model.entity.Videojuego;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class VideojuegoService {

    @Autowired
    private FirebaseService firebase;

    private void validarVideojuego(Videojuego v) {
        if (v.getTitulo() == null || v.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }

        List<String> plataformasValidas = Arrays.asList("PC", "PlayStation", "Xbox", "Switch");
        if (v.getPlataforma() == null || !plataformasValidas.contains(v.getPlataforma())) {
            throw new IllegalArgumentException("Plataforma no válida. Debe ser: " + plataformasValidas);
        }

        if (v.getAnioLanzamiento() == null ||
                v.getAnioLanzamiento() < 1980 ||
                v.getAnioLanzamiento() > 2026) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 1980 y 2026");
        }

        List<String> categoriasValidas = Arrays.asList("Shooter", "RPG", "MOBA", "Deportes", "Estrategia");
        if (v.getCategoria() == null || !categoriasValidas.contains(v.getCategoria())) {
            throw new IllegalArgumentException("Categoría no válida. Debe ser: " + categoriasValidas);
        }
    }

    private void validarMision(Mision m) {
        if (m.getNombre() == null || m.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la misión no puede estar vacío");
        }

        List<String> dificultadesValidas = Arrays.asList("Fácil", "Normal", "Difícil", "Extrema");
        if (m.getDificultad() == null || !dificultadesValidas.contains(m.getDificultad())) {
            throw new IllegalArgumentException("Dificultad no válida. Debe ser: " + dificultadesValidas);
        }

        if (m.getDuracionMinutos() <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que 0");
        }

        if (m.getExperienciaOtorgada() < 100 || m.getExperienciaOtorgada() > 10000) {
            throw new IllegalArgumentException("La experiencia otorgada debe estar entre 100 y 10.000");
        }
    }

    public String crearVideojuego(Videojuego videojuego) throws ExecutionException, InterruptedException {
        validarVideojuego(videojuego);

        DocumentReference docRef = firebase.getFirestore().collection("videojuegos").document();
        videojuego.setId(docRef.getId());
        docRef.set(videojuego).get();
        return docRef.getId();
    }

    public Videojuego obtenerVideojuego(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firebase.getFirestore().collection("videojuegos").document(id);
        DocumentSnapshot document = docRef.get().get();

        if (document.exists()) {
            return document.toObject(Videojuego.class);
        }
        return null;
    }

    public Iterable<QueryDocumentSnapshot> obtenerTodosVideojuegos() throws ExecutionException, InterruptedException {
        return firebase.getFirestore()
                .collection("videojuegos")
                .get().get()
                .getDocuments();
    }

    public boolean actualizarVideojuego(String id, Videojuego videojuego) throws ExecutionException, InterruptedException {
        validarVideojuego(videojuego);

        Firestore db = firebase.getFirestore();
        DocumentReference docRef = db.collection("videojuegos").document(id);
        DocumentSnapshot snapshot = docRef.get().get();

        if (!snapshot.exists()) {
            return false;
        }

        videojuego.setId(id);
        docRef.set(videojuego).get();
        return true;
    }

    public boolean eliminarVideojuego(String id) throws ExecutionException, InterruptedException {
        Firestore db = firebase.getFirestore();
        DocumentReference docRef = db.collection("videojuegos").document(id);

        if (!docRef.get().get().exists()) {
            return false;
        }

        Iterable<QueryDocumentSnapshot> misiones = obtenerMisiones(id);
        if (misiones != null) {
            for (QueryDocumentSnapshot m : misiones) {
                db.collection("videojuegos")
                        .document(id)
                        .collection("misiones")
                        .document(m.getId())
                        .delete();
            }
        }

        docRef.delete();
        return true;
    }

    public Iterable<QueryDocumentSnapshot> obtenerMisiones(String videojuegoId) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return null;
        }

        return videojuegoRef.collection("misiones").get().get().getDocuments();
    }

    public String agregarMision(String videojuegoId, Mision mision) throws ExecutionException, InterruptedException {

        validarMision(mision);

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return null;
        }

        CollectionReference misionesCol = videojuegoRef.collection("misiones");
        QuerySnapshot snapshot = misionesCol.get().get();

        if (snapshot.size() >= 20) {
            throw new IllegalArgumentException("No se permiten más de 20 misiones por videojuego");
        }

        for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
            Mision existente = doc.toObject(Mision.class);
            if (existente.getNombre() != null &&
                    existente.getNombre().equalsIgnoreCase(mision.getNombre())) {
                throw new IllegalArgumentException("Ya existe una misión con ese nombre en este videojuego");
            }
        }

        DocumentReference misionRef = misionesCol.document();
        mision.setId(misionRef.getId());
        misionRef.set(mision).get();

        return misionRef.getId();
    }

    public boolean actualizarMision(String videojuegoId, String misionId, Mision mision) throws ExecutionException, InterruptedException {

        validarMision(mision);

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return false;
        }

        CollectionReference misionesCol = videojuegoRef.collection("misiones");

        DocumentReference misionRef = misionesCol.document(misionId);
        DocumentSnapshot misionSnap = misionRef.get().get();
        if (!misionSnap.exists()) {
            return false;
        }

        QuerySnapshot snapshot = misionesCol.get().get();
        for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
            if (!doc.getId().equals(misionId)) {
                Mision otra = doc.toObject(Mision.class);
                if (otra.getNombre() != null &&
                        otra.getNombre().equalsIgnoreCase(mision.getNombre())) {
                    throw new IllegalArgumentException("Ya existe otra misión con ese nombre en este videojuego");
                }
            }
        }

        mision.setId(misionId);
        misionRef.set(mision).get();
        return true;
    }

    public boolean eliminarMision(String videojuegoId, String misionId) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return false;
        }

        DocumentReference misionRef =
                videojuegoRef.collection("misiones").document(misionId);

        if (!misionRef.get().get().exists()) {
            return false;
        }

        misionRef.delete();
        return true;
    }

    public Iterable<QueryDocumentSnapshot> obtenerVideojuegosPorPlataforma(String plataforma) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();

        Query query = db.collection("videojuegos")
                .whereEqualTo("plataforma", plataforma);

        return query.get().get().getDocuments();
    }

    public Iterable<QueryDocumentSnapshot> filtrarVideojuegosPorCategoriaYPlataforma(String categoria, String plataforma) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();

        Query query = db.collection("videojuegos")
                .whereEqualTo("categoria", categoria)
                .whereEqualTo("plataforma", plataforma);

        return query.get().get().getDocuments();
    }

    public Iterable<QueryDocumentSnapshot> obtenerMisionesPorExperiencia(String videojuegoId, int minExp) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return null;
        }

        Query query = videojuegoRef.collection("misiones")
                .whereGreaterThanOrEqualTo("experienciaOtorgada", minExp);

        return query.get().get().getDocuments();
    }

    public Iterable<QueryDocumentSnapshot> obtenerMisionesPorDificultad(String videojuegoId, String dificultad) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return null;
        }

        Query query = videojuegoRef.collection("misiones")
                .whereEqualTo("dificultad", dificultad);

        return query.get().get().getDocuments();
    }

    public Iterable<QueryDocumentSnapshot> obtenerMisionesOrdenadasPorDuracion(String videojuegoId) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();
        DocumentReference videojuegoRef = db.collection("videojuegos").document(videojuegoId);

        if (!videojuegoRef.get().get().exists()) {
            return null;
        }

        Query query = videojuegoRef.collection("misiones")
                .orderBy("duracionMinutos");

        return query.get().get().getDocuments();
    }

    public Iterable<QueryDocumentSnapshot> obtenerVideojuegosMasRecientes(int x) throws ExecutionException, InterruptedException {

        if (x <= 0) {
            throw new IllegalArgumentException("El número de videojuegos debe ser mayor que 0");
        }

        Firestore db = firebase.getFirestore();

        Query query = db.collection("videojuegos")
                .orderBy("anioLanzamiento", Query.Direction.DESCENDING)
                .limit(x);

        return query.get().get().getDocuments();
    }

    public Iterable<QueryDocumentSnapshot> obtenerVideojuegosPaginados(String startAt, Integer limit) throws ExecutionException, InterruptedException {

        Firestore db = firebase.getFirestore();
        CollectionReference colRef = db.collection("videojuegos");

        Query query = colRef.orderBy("titulo");

        if (startAt != null && !startAt.isEmpty()) {
            query = query.startAt(startAt);
        }

        if (limit != null && limit > 0) {
            query = query.limit(limit);
        }

        return query.get().get().getDocuments();
    }

}

