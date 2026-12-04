package com.familiaikeno.amigosecreto.projection;

import java.time.LocalDateTime;

public interface amigoSorteadoProjection {

    String getNome();
    LocalDateTime getDataHoraSorteio();
    byte[] getFotoamigo();

}
