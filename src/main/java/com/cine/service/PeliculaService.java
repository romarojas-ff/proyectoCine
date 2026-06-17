package com.cine.service;

import com.cine.model.Pelicula;
import com.cine.repository.PeliculaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Servicio que encapsula la lógica de negocio para las Películas.
 */
@Service
public class PeliculaService {

    private final PeliculaRepository peliculaRepository;

    // Inyección por constructor (recomendada en Spring)
    public PeliculaService(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    /**
     * Obtiene una lista con todas las películas registradas.
     */
    public List<Pelicula> listarTodas() {
        List<Pelicula> peliculas = new ArrayList<>();
        peliculaRepository.findAll()
        .forEach(peliculas::add);
        return peliculas;
    }

    /**
     * Guarda o actualiza una película en la base de datos.
     */
    public Pelicula guardar(Pelicula pelicula) {
        return peliculaRepository.save(pelicula);
    }

    /**
     * Busca una película específica por su ID.
     */
    public Optional<Pelicula> buscarPorId(Long id) {
        return peliculaRepository.findById(id);
    }

    /**
     * Elimina una película por su ID.
     */
    public void eliminar(Long id) {
        peliculaRepository.deleteById(id);
    }

    /**
     * Vende entradas para una película específica si hay asientos suficientes.
     * Incrementa la cantidad de entradas vendidas y persiste el cambio.
     *
     * @param id       ID de la película.
     * @param cantidad Cantidad de entradas a comprar.
     * @return true si la venta fue exitosa, false de lo contrario.
     */
    @Transactional
    public boolean venderEntrada(Long id, int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        
        Optional<Pelicula> optionalPelicula = peliculaRepository.findById(id);
        if (optionalPelicula.isPresent()) {
            Pelicula pelicula = optionalPelicula.get();
            if (pelicula.getAsientosDisponibles() >= cantidad) {
                pelicula.setEntradasVendidas(pelicula.getEntradasVendidas() + cantidad);
                peliculaRepository.save(pelicula);
                return true;
            }
        }
        return false;
    }
}
