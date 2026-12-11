package com.vicente.pacientes;

import com.vicente.commons.exceptions.GlobalExceptionHandler;
import com.vicente.pacientes.client.CitasClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@SpringBootApplication()
@Import(GlobalExceptionHandler.class)
@EnableFeignClients(clients = CitasClient.class)
public class PacientesApplication {

    public static void main(String[] args) {
        SpringApplication.run(PacientesApplication.class, args);
    }
}
