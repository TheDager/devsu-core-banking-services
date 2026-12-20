package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.devsu.hackerearth.backend.client.exception.NotFoundException;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@Service
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;
	private final ClientSyncPublisher clientSyncPublisher;

	public ClientServiceImpl(ClientRepository clientRepository) {
		this(clientRepository, null);
	}

	@Autowired
	public ClientServiceImpl(ClientRepository clientRepository, ClientSyncPublisher clientSyncPublisher) {
		this.clientRepository = clientRepository;
		this.clientSyncPublisher = clientSyncPublisher;
	}

	// FIND ALL CLIENTS
	@Override
	@Transactional(readOnly = true)
	public List<ClientDto> getAll() {
		return clientRepository.findAll().stream().map(ClientMapper::toDto).collect(Collectors.toList());
	}

	// FIND BY ID
	@Override
	@Transactional(readOnly = true)
	public ClientDto getById(Long id) {

		return ClientMapper.toDto(findClient(id));
	}

	// CREATE CLIENT
	@Override
	@Transactional
	public ClientDto create(ClientDto clientDto) {
		Client client = new Client();
		ClientMapper.copy(clientDto, client);
		Client saved = clientRepository.save(client);
		publishUpsertAfterCommit(saved);
		return ClientMapper.toDto(saved);
	}

	// UPDATE CLIENT
	@Override
	@Transactional
	public ClientDto update(ClientDto clientDto) {
		if (clientDto.getId() == null) {
			throw new IllegalArgumentException("El id del cliente es obligatorio");
		}
		Client client = findClient(clientDto.getId());
		if (client == null) {
			return null;
		}
		ClientMapper.copy(clientDto, client);
		Client saved = clientRepository.save(client);
		publishUpsertAfterCommit(saved);
		return ClientMapper.toDto(saved);
	}

	// PARTIAL UPDATE
	@Override
	@Transactional
	public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
		Client client = findClient(id);
		if (partialClientDto != null) {
			client.setActive(partialClientDto.isActive());
		}
		Client saved = clientRepository.save(client);
		publishUpsertAfterCommit(saved);
		return ClientMapper.toDto(saved);
	}

	// DELETE CLIENT
	@Override
	@Transactional
	public void deleteById(Long id) {
		findClient(id);
		clientRepository.deleteById(id);
		publishDeleteAfterCommit(id);
	}

	private Client findClient(Long id) {
		return clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Cliente no encontrado"));
	}

	private void publishUpsertAfterCommit(Client client) {
		if (clientSyncPublisher == null) {
			return;
		}
		var message = ClientMapper.toSyncMessage(client);
		runAfterCommit(() -> clientSyncPublisher.publishUpsert(message));
	}

	private void publishDeleteAfterCommit(Long id) {
		if (clientSyncPublisher == null) {
			return;
		}
		runAfterCommit(() -> clientSyncPublisher.publishDelete(id));
	}

	private void runAfterCommit(Runnable action) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					action.run();
				}
			});
			return;
		}
		action.run();
	}

}
