package com.vicente.medicos;

import com.vicente.medicos.client.CitasIntegridadClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.vicente.medicos", "com.vicente.commons"})
@EnableFeignClients(clients = CitasIntegridadClient.class)
public class MedicosApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedicosApplication.class, args);
	}

}
