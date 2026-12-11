package com.vicente.medicos.client;


import com.vicente.commons.configuration.FeingClientConfig;
import com.vicente.commons.dto.citas.CitasMedicoIntegridadResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "citas", configuration = FeingClientConfig.class)
public interface CitasIntegridadClient {

    @GetMapping("/integridad/medicos/{idMedico}/citas")
    CitasMedicoIntegridadResponse consultarIntegridadDeMedico(
            @PathVariable("idMedico") Long idMedico);
}
