package com.devsu.hackerearth.backend.account.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.hackerearth.backend.account.model.dto.ClientMirrorDto;
import com.devsu.hackerearth.backend.account.service.ClientMirrorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/internal/clients")
@Tag(name = "Client sync", description = "Replica asincrona de cliente para cuentas")
public class ClientMirrorController {

  private ClientMirrorService clientMirrorService;

  public ClientMirrorController(ClientMirrorService clientMirrorService){
    this.clientMirrorService = clientMirrorService;
  }

  @PostMapping
  @Operation(summary = "Crear o actualizar la replica de un cliente")
  public ResponseEntity<Void> upset(@RequestBody ClientMirrorDto clientMirrorDto){
    clientMirrorService.upsert(clientMirrorDto);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Eliminar la replica de un cliente")
  public ResponseEntity<Void> delete(@PathVariable Long id){
    clientMirrorService.delete(id);
    return ResponseEntity.noContent().build();
  }

}
