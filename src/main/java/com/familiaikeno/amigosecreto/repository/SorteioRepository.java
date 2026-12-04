package com.familiaikeno.amigosecreto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.familiaikeno.amigosecreto.model.sorteio;
import com.familiaikeno.amigosecreto.projection.amigoSorteadoProjection;

public interface SorteioRepository extends JpaRepository<sorteio, Long> {


    @Query(value = "SELECT cod_amigo, nome FROM amigosecreto.amigo WHERE cod_amigo = :amigoId", nativeQuery = true)
    List<String> findAmigoExists(@Param("amigoId") String amigoId);

    //verifica seu amigo sorteado.
    @Query(value = "SELECT amigo.nome, sorteio.data_hora_sorteio, amigo.fotoamigo FROM amigosecreto.sorteio INNER JOIN amigosecreto.amigo ON sorteio.sorteado_id = amigo.cod_amigo WHERE sorteio.amigo_id = :amigoId", nativeQuery = true)
    List<amigoSorteadoProjection> findIdsByAmigoId(@Param("amigoId") String amigoId);

    @Query(value = "SELECT cod_amigo FROM amigosecreto.amigo WHERE cod_amigo != :amigoId", nativeQuery = true)
    List<String> findAllAmigoIds(@Param("amigoId") String amigoId);

    @Query(value = "SELECT sorteado_id FROM amigosecreto.sorteio", nativeQuery = true)
    List<String> findAllSorteadoIds();

    @Modifying
    @Query(value = "INSERT INTO amigosecreto.sorteio (amigo_id, sorteado_id, data_hora_sorteio) VALUES (:amigoId, :sorteadoId, CURRENT_TIMESTAMP)", nativeQuery = true)
    int insertSorteio(@Param("amigoId") String amigoId, @Param("sorteadoId") String sorteadoId);

    @Query(value = "SELECT nome FROM amigosecreto.amigo WHERE cod_amigo = :amigoId", nativeQuery = true)
    String findAmigoNome(@Param("amigoId") String amigoId);

    
    
}
