package com.familiaikeno.amigosecreto.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;


@Entity
@Data
@Table(name = "sorteio", schema = "amigosecreto") 
public class sorteio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public String amigo_id;
    public String sorteado_id;
    @CreationTimestamp
    @Column(updatable = false)
    public LocalDateTime dataHoraSorteio;

}
