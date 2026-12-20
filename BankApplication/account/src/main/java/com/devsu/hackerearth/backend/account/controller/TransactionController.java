package com.devsu.hackerearth.backend.account.controller;

import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions", description = "Movimientos, saldo y estado de cuenta")
public class TransactionController {

	private final TransactionService transactionService;

	public TransactionController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}

	@GetMapping
	@Operation(summary = "Lista de movimientos")
	public ResponseEntity<List<TransactionDto>> getAll() {
		return ResponseEntity.ok(transactionService.getAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtener un movimiento por Id")
	public ResponseEntity<TransactionDto> get(@PathVariable Long id) {
		TransactionDto transactionDto = transactionService.getById(id);
		if(transactionDto == null){
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(transactionDto);
	}

	@PostMapping
	@Operation(summary = "Registrar un movimiento. El monto puede llegar a ser positivo o negativo")
	public ResponseEntity<TransactionDto> create(@RequestBody TransactionDto transactionDto) {
		TransactionDto createdTransaction = transactionService.create(transactionDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
	}

	@GetMapping("/clients/{clientId}/report")
	@Operation(summary = "Estado de cuenta por cliente y por rango de fechas")
	public ResponseEntity<List<BankStatementDto>> report(@PathVariable Long clientId,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateTransactionStart,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateTransactionEnd) {
		return ResponseEntity.ok(
				transactionService.getAllByAccountClientIdAndDateBetween(clientId, dateTransactionStart, dateTransactionEnd));
	}

	@GetMapping("/last/{accountId}")
	@Operation(summary = "Ultimo movimiento de una cuenta")
	public ResponseEntity<TransactionDto> gettLastByAccountId(@PathVariable Long accountId){
		TransactionDto lastTransaction = transactionService.getLastByAccountId(accountId);
		if(lastTransaction == null){
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(lastTransaction);
	}
}
