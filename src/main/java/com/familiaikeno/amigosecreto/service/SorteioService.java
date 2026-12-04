package com.familiaikeno.amigosecreto.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.familiaikeno.amigosecreto.projection.amigoSorteadoProjection;
import com.familiaikeno.amigosecreto.repository.SorteioRepository;

import java.util.HashSet;
import java.util.Set;

@Service 
public class SorteioService {

    private final SorteioRepository sorteioRepository;

    public SorteioService(SorteioRepository sorteioRepository) {
        this.sorteioRepository = sorteioRepository;
    }

    public List<amigoSorteadoProjection> verificaAmigoSorteado(String amigoId) {
        return sorteioRepository.findIdsByAmigoId(amigoId);
    }

    public List<String> verificaUsuarioAmigo( String amigoIdParam ) {
        return sorteioRepository.findAmigoExists(amigoIdParam);
    }

        public String verificaNomeAmigo( String amigoIdParam ) {
        return sorteioRepository.findAmigoNome(amigoIdParam);
    }

    public List<String> buscarAmigosSemSorteio(String amigoIdParam) {
        List<String> amigoIds = sorteioRepository.findAllAmigoIds(amigoIdParam);
        Set<String> sorteadoIds = new HashSet<>(sorteioRepository.findAllSorteadoIds());

        return amigoIds.stream()
                .filter(amigoId -> !sorteadoIds.contains(amigoId))
                .toList();
    }

    @Transactional
    public String sortearAmigo(String amigoId) {
        
        List<amigoSorteadoProjection> seuAmigoSorteado = verificaAmigoSorteado(amigoId);
         if (!seuAmigoSorteado.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Você já tem amigo sorteado.");
        }        
        
        
        List<String> amigosDisponiveis = buscarAmigosSemSorteio(amigoId);
        if (amigosDisponiveis.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Não há amigos disponíveis para sortear.");
        }      


        String sorteadoId = amigosDisponiveis.get(
            ThreadLocalRandom.current().nextInt(amigosDisponiveis.size()));
        int inseridos = sorteioRepository.insertSorteio(amigoId, sorteadoId);
        if (inseridos != 1) {
            throw new IllegalStateException("Não foi possível registrar o sorteio.");
        }

        String nomeAmigoSorteado = verificaNomeAmigo(sorteadoId);

        return nomeAmigoSorteado;
    }
}
