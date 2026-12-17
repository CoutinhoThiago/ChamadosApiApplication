package com.ChamadosApiApplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.ChamadosApiApplication.config.DatabaseBootstrap;

@SpringBootApplication
public class ChamadosApiApplication {

	public static void main(String[] args) {
		//Garantir o banco de dados antes
		DatabaseBootstrap.ensureDatabaseExists();

		SpringApplication.run(ChamadosApiApplication.class, args);
	}

}
