package com.familiaikeno.amigosecreto.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.familiaikeno.amigosecreto.dto.amigoDTO;
import com.familiaikeno.amigosecreto.projection.amigoSorteadoProjection;
import com.familiaikeno.amigosecreto.service.SorteioService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/v1/amigosecreto")
@SecurityRequirement(name = "bearerAuth")
public class AmigoController {

    private final SorteioService service;

    public AmigoController (SorteioService service) {
        this.service = service;
    }

    @Operation(summary = "Consultar o resultado do sorteio de um usuário")
    @PostMapping("/verificasorteio")
    public ResponseEntity<Map<String, Object>> verificaSorteio(@RequestBody amigoDTO request) {
        List<amigoSorteadoProjection> amigoSorteado = service.verificaAmigoSorteado(request.strAmigo_id());
        if (amigoSorteado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        amigoSorteadoProjection sorteado = amigoSorteado.get(0);
        Map<String, Object> jsonSaida = new LinkedHashMap<>();
        jsonSaida.put("nome", sorteado.getNome());
        jsonSaida.put("dataHoraSorteio", sorteado.getDataHoraSorteio());
        jsonSaida.put("fotoamigo", sorteado.getFotoamigo());

        return ResponseEntity.ok(jsonSaida);
    }
    
    @Operation(summary = "Sortear um amigo para o usuário")
    @PostMapping("/sortearamigo")
    public ResponseEntity<Map<String, Object>> sortearAmigo(@RequestBody amigoDTO request) {
        //TODO: process POST request

        if (request.strAmigo_id().length() > 0) {
            if(service.verificaUsuarioAmigo(request.strAmigo_id()).size() < 1 ){
              throw new IllegalStateException("Usuario não está na lista de amigos. Contatar administrador");              
            }
        } else {
            throw new IllegalStateException("Ingresse Usuario");
        }

        String nomeSorteado = service.sortearAmigo(request.strAmigo_id());
        
        Map<String, Object> jsonSaida = Map.of(
            "nomeSorteado", nomeSorteado
        );

        return ResponseEntity.ok(jsonSaida);
    }


}
