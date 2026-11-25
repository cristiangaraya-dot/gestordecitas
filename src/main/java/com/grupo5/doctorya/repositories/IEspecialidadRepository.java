package com.grupo5.doctorya.repositories;

import com.grupo5.doctorya.entities.Especialidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEspecialidadRepository extends JpaRepository<Especialidad, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);
}
