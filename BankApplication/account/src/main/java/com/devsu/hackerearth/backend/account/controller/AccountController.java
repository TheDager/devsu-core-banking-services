package com.devsu.hackerearth.backend.account.controller;

import java.util.List;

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

import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.service.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/accounts")
@Tag(name="Accounts", description ="CRUD de cuentas bancarias")
public class AccountController {

	private final AccountService accountService;


	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@GetMapping
	@Operation(summary = "Listar cuentas")
	public ResponseEntity<List<AccountDto>> getAll(){
		return ResponseEntity.ok(accountService.getAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtener una cuenta por id")
	public ResponseEntity<AccountDto> get(@PathVariable Long id){
		AccountDto accountDto = accountService.getById(id);
		if(accountDto == null){
			return ResponseEntity.notFound().build();
		}
		return  ResponseEntity.ok(accountDto);
	}

	@PostMapping
	@Operation(summary = "Crear una cuenta")
	public ResponseEntity<AccountDto> create(@RequestBody AccountDto accountDto){
		AccountDto createdAccount = accountService.create(accountDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Actualizar cuenta")
	public ResponseEntity<AccountDto> update(@PathVariable Long id, @RequestBody AccountDto accountDto){
		accountDto.setId(id);
		AccountDto updaAccount = accountService.update(accountDto);
		if(updaAccount == null){
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(updaAccount);
	}

	@PatchMapping("/{id}")
	@Operation(summary = "Activar o desactivar una cuenta")
	public ResponseEntity<AccountDto> partialUpdate(@PathVariable Long id, @RequestBody PartialAccountDto partialAccountDto){
		AccountDto updateAccount = accountService.partialUpdate(id, partialAccountDto);
		if(updateAccount == null){
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(updateAccount);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Eliminar una cuenta")
	public ResponseEntity<Void> delete(@PathVariable Long id){
		accountService.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}

