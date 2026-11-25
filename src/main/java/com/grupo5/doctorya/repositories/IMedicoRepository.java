package com.grupo5.doctorya.repositories;

import com.grupo5.doctorya.entities.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IMedicoRepository extends JpaRepository<Medico, Integer> {

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, Integer id);

    boolean existsByRegistroMedico(String registroMedico);

    boolean existsByRegistroMedicoAndIdNot(String registroMedico, Integer id);
}
