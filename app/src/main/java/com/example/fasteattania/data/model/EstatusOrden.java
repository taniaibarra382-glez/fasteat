package com.example.fasteattania.data.model;

public class EstatusOrden {
    public static final String RECIBIDO = "recibido";
    public static final String PREPARANDO = "preparando";
    public static final String LISTO = "listo";
    public static final String ENTREGADO = "entregado";

    public static String getDisplayName(String estatus) {
        if (estatus == null) return "";
        switch (estatus.toLowerCase()) {
            case RECIBIDO:
                return "Recibido";
            case PREPARANDO:
                return "En Preparación";
            case LISTO:
                return "¡Listo para Recoger!";
            case ENTREGADO:
                return "Entregado";
            default:
                if (estatus.length() > 0) {
                    return estatus.substring(0, 1).toUpperCase() + estatus.substring(1).toLowerCase();
                }
                return estatus;
        }
    }

    public static String getNextStatus(String currentEstatus) {
        if (currentEstatus == null) return null;
        switch (currentEstatus.toLowerCase()) {
            case RECIBIDO:
                return PREPARANDO;
            case PREPARANDO:
                return LISTO;
            case LISTO:
                return ENTREGADO;
            default:
                return null;
        }
    }

    public static String getNextActionName(String currentEstatus) {
        if (currentEstatus == null) return null;
        switch (currentEstatus.toLowerCase()) {
            case RECIBIDO:
                return "Iniciar Preparación";
            case PREPARANDO:
                return "Marcar como Listo";
            case LISTO:
                return "Marcar Entregado";
            default:
                return null;
        }
    }
}
