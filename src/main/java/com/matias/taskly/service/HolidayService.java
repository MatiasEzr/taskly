package com.matias.taskly.service;

import com.matias.taskly.dto.holiday.HolidayResponseDTO;
import com.matias.taskly.dto.holiday.NextHolidayResponseDTO;
import com.matias.taskly.exceptions.ExternalApiException;
import com.matias.taskly.integration.argentinadatos.ArgentinaDatosClient;
import com.matias.taskly.integration.argentinadatos.dto.ArgentinaHolidayApiDTO;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class HolidayService {


    private static final ZoneId ARGENTINA_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");

    // Cliente OpenFeign encargado de llamar a la API externa de Argentina Datos.
    // Este service no construye manualmente requests HTTP:
    // delega esa comunicación externa en ArgentinaDatosClient.
    private final ArgentinaDatosClient argentinaDatosClient;

    public HolidayService(ArgentinaDatosClient argentinaDatosClient) {
        this.argentinaDatosClient = argentinaDatosClient;
    }

    /**
     * Obtiene la lista de feriados argentinos para un año determinado.
     *
     * Si el cliente envía un año, se consulta ese año.
     * Si el cliente no envía ningún año, se usa el año actual según la zona horaria de Argentina.
     *
     * Este método llama a la API externa usando ArgentinaDatosClient,
     * recibe una lista de ArgentinaHolidayApiDTO y la transforma en una lista
     * de HolidayResponseDTO, que es el DTO propio que devuelve nuestra API.
     *
     * Si ocurre un error al comunicarse con la API externa,
     * captura la FeignException y lanza una ExternalApiException.
     */
    public List<HolidayResponseDTO> getArgentineHolidays(Integer year) {
        int targetYear = year != null
                ? year
                : LocalDate.now(ARGENTINA_ZONE).getYear();

        try {
            return argentinaDatosClient.getHolidaysByYear(targetYear)
                    .stream()
                    .map(this::toResponseDTO)
                    .toList();
        } catch (FeignException e) {
            throw new ExternalApiException("No se pudo consultar la API de feriados argentinos", e);
        }
    }

    /**
     * Busca el próximo feriado argentino a partir de la fecha actual.
     *
     * Primero obtiene la fecha de hoy según la zona horaria de Argentina.
     * Después consulta los feriados del año actual en la API externa.
     *
     * Con stream(), filtra los feriados para quedarse solo con los que son hoy
     * o posteriores a hoy. Luego elige el más cercano usando min() y comparando
     * por fecha.
     *
     * Si encuentra un feriado, lo transforma en NextHolidayResponseDTO,
     * incluyendo la cantidad de días que faltan desde hoy hasta ese feriado.
     *
     * Devuelve Optional<NextHolidayResponseDTO> porque puede pasar que no haya
     * ningún feriado restante en el año actual.
     *
     * Si ocurre un error al comunicarse con la API externa,
     * captura la FeignException y lanza una ExternalApiException.
     */
    public Optional<NextHolidayResponseDTO> getNextArgentineHoliday() {
        LocalDate today = LocalDate.now(ARGENTINA_ZONE);
        int currentYear = today.getYear();

        try {
            return argentinaDatosClient.getHolidaysByYear(currentYear)
                    .stream()
                    .filter(holiday -> !holiday.fecha().isBefore(today))
                    .min(Comparator.comparing(ArgentinaHolidayApiDTO::fecha))
                    .map(holiday -> new NextHolidayResponseDTO(
                            holiday.fecha(),
                            holiday.nombre(),
                            holiday.tipo(),
                            ChronoUnit.DAYS.between(today, holiday.fecha())
                    ));
        } catch (FeignException e) {
            throw new ExternalApiException("No se pudo consultar el próximo feriado argentino", e);
        }
    }

    /**
     * Convierte un DTO recibido desde la API externa en un DTO propio de nuestra API.
     *
     * ArgentinaHolidayApiDTO representa el formato de datos de Argentina Datos.
     * HolidayResponseDTO representa el formato que Taskly API quiere devolver
     * a su frontend o a cualquier cliente externo.
     *
     * Este método evita devolver directamente el DTO de la API externa.
     * Así, si Argentina Datos cambia nombres o estructura en el futuro,
     * el cambio queda aislado en la capa de integración/mapeo.
     *
     * Más adelante este método podría moverse a un mapper específico,
     * por ejemplo HolidayMapper.
     */
    private HolidayResponseDTO toResponseDTO(ArgentinaHolidayApiDTO holiday) {
        return new HolidayResponseDTO(
                holiday.fecha(),
                holiday.nombre(),
                holiday.tipo()
        );
    }
}