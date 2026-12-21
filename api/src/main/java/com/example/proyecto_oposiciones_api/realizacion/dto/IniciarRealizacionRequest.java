package com.example.proyecto_oposiciones_api.realizacion.dto;

import com.example.proyecto_oposiciones_api.realizacion.domain.ModoRealizacion;

public record IniciarRealizacionRequest(ModoRealizacion modo){
    public  ModoRealizacion modoEfectivo(){
        return modo != null ? modo : ModoRealizacion.PRACTICA;
    }

}
