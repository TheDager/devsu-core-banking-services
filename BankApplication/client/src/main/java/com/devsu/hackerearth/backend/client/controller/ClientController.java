package com.devsu.hackerearth.backend.client.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "apis clientes")
public class ClientController {

	private final ClientService clientService;


	public ClientController(ClientService clientService) {
		this.clientService = clientService;
	}

	@GetMapping
	@Operation(summary = "Listar Clientes")
	public ResponseEntity<List<ClientDto>> getAll(){
		return ResponseEntity.ok(clientService.getAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtener un cliente por id")
	public ResponseEntity<ClientDto> get(@PathVariable Long id){
		return ResponseEntity.ok(clientService.getById(id));
	}

	@PostMapping
	@Operation(summary = "Crear un cliente")
	public ResponseEntity<ClientDto> create(@Valid @RequestBody ClientDto clientDto){
		ClientDto createdClient = clientService.create(clientDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdClient);

	}

	@PutMapping("/{id}")
	@Operation(summary = "Actualizar un cliente")
	public ResponseEntity<ClientDto> update(@PathVariable Long id, @RequestBody ClientDto clientDto){
		clientDto.setId(id);
		return ResponseEntity.ok(clientService.update(clientDto));
	}

	@PatchMapping("/{id}")
	@Operation(summary = "activar o desactivar un cliente")
	public ResponseEntity<ClientDto> partialUpdate(@PathVariable Long id, @RequestBody PartialClientDto partialClientDto){
		return ResponseEntity.ok(clientService.partialUpdate(id,partialClientDto));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Eliminar un cliente")
	public ResponseEntity<Void> delete(@PathVariable Long id){
	clientService.deleteById(id);
	return ResponseEntity.noContent().build();
	}
}
