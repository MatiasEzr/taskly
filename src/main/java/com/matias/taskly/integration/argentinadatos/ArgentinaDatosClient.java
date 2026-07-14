package com.matias.taskly.integration.argentinadatos;

import com.matias.taskly.integration.argentinadatos.dto.ArgentinaHolidayApiDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Cliente HTTP para comunicarse con la API externa de Argentina Datos.
 *
 * Esta interfaz no tiene implementación manual.
 * OpenFeign genera automáticamente una implementación en tiempo de ejecución.
 *
 * La idea es que desde nuestro service podamos llamar a un método Java normal,
 * por ejemplo:
 *
 * argentinaDatosClient.getHolidaysByYear(2026);
 *
 * y OpenFeign se encargue internamente de hacer una request HTTP real hacia:
 *
 * https://api.argentinadatos.com/v1/feriados/2026
 */
@FeignClient(
        // Nombre interno del cliente Feign dentro de Spring.
        // Sirve para identificar este cliente en logs, configuración,
        // métricas o posibles configuraciones específicas de Feign.
        name = "argentinaDatosClient",

        // URL base de la API externa.
        // No la escribimos fija en el código para poder cambiarla desde application.properties
        // o desde variables de entorno sin recompilar la aplicación.
        //
        // Por ejemplo, en application.properties podrías tener:
        //
        // external-apis.argentina-datos.base-url=https://api.argentinadatos.com
        url = "${external-apis.argentina-datos.base-url}"
)
public interface ArgentinaDatosClient {

    /**
     * Obtiene la lista de feriados argentinos para un año determinado.
     *
     * Este método parece un método Java común, pero en realidad OpenFeign
     * lo transforma en una llamada HTTP GET hacia la API externa.
     *
     * Si llamamos:
     *
     * getHolidaysByYear(2026)
     *
     * OpenFeign hará una request a:
     *
     * GET /v1/feriados/2026
     *
     * sumando ese path a la URL base configurada en @FeignClient.
     *
     * La respuesta JSON de la API externa se convierte automáticamente
     * en una lista de ArgentinaHolidayApiDTO.
     */
    @GetMapping("/v1/feriados/{year}")
    List<ArgentinaHolidayApiDTO> getHolidaysByYear(
            // Toma el valor del parámetro Java "year"
            // y lo coloca dentro del placeholder {year} de la URL.
            //
            // Ejemplo:
            // year = 2026
            // URL final = /v1/feriados/2026
            @PathVariable("year") int year
    );




}