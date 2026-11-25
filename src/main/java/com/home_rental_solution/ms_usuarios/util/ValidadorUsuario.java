package com.home_rental_solution.ms_usuarios.util;

import java.util.List;

// Las mismas reglas que valida el frontend (utils/validaciones.js),
// repetidas aquí porque el backend no puede confiar en lo que llega del navegador.
public final class ValidadorUsuario {

    private static final List<String> DOMINIOS_PERMITIDOS = List.of("duoc.cl", "profesor.duoc.cl", "gmail.com");

    private ValidadorUsuario() {
    }

    // Dígito verificador del RUN con el algoritmo módulo 11
    public static String calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }

    // Recibe el RUN sin puntos ni guion (el formato ya lo revisó el DTO)
    public static void validarRun(String run) {
        String cuerpo = run.substring(0, run.length() - 1);
        String digito = run.substring(run.length() - 1);
        if (!calcularDigitoVerificador(cuerpo).equals(digito)) {
            throw new IllegalArgumentException("El RUN no es válido: revisa el dígito verificador");
        }
    }

    public static void validarDominio(String correo) {
        String dominio = correo.substring(correo.indexOf('@') + 1);
        if (!DOMINIOS_PERMITIDOS.contains(dominio)) {
            throw new IllegalArgumentException("Solo se aceptan correos @duoc.cl, @profesor.duoc.cl y @gmail.com");
        }
    }
}
