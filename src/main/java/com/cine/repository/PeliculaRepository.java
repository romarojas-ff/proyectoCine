package com.cine.repository;

import com.cine.model.Pelicula;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
  * Repositorio de persistencia JPA para la entidad Pelicula.
  * Extiende CrudRepository para heredar las operaciones CRUD automáticas.
  */
@Repository
public interface PeliculaRepository extends CrudRepository<Pelicula, Long> {
}
