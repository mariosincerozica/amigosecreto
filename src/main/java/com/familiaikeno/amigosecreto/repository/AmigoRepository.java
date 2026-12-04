package com.familiaikeno.amigosecreto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.familiaikeno.amigosecreto.model.amigo;

public interface AmigoRepository extends JpaRepository<amigo, Long> {
}
