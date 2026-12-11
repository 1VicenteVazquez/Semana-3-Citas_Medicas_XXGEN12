package com.vicente.pacientes.client;

import com.vicente.commons.configuration.FeingClientConfig;
import com.vicente.commons.dto.citas.CitasBloqueantesResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "citas", configuration = FeingClientConfig.class)
public interface CitasClient {

    @GetMapping("/integridad/pacientes/{idPaciente}/citas-bloqueantes")
    CitasBloqueantesResponse consultarCitasBloqueantes(
            @PathVariable("idPaciente") Long idPaciente);
}
