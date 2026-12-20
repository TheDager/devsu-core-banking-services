package com.devsu.hackerearth.backend.account.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.model.ClientMirror;
import com.devsu.hackerearth.backend.account.model.dto.ClientMirrorDto;
import com.devsu.hackerearth.backend.account.repository.ClientMirrorRepository;

@Service
public class ClientMirrorService {

  private final ClientMirrorRepository clientMirrorRepository;

  public ClientMirrorService(ClientMirrorRepository clientMirrorRepository){
    this.clientMirrorRepository = clientMirrorRepository;
  }

  @Transactional
  public void upsert(ClientMirrorDto dto){
    if(dto.getId() == null){
     throw new IllegalArgumentException("El id del cliente es obligatorio");
    }
    ClientMirror mirror = clientMirrorRepository.findById(dto.getId()).orElse(null);
    if(mirror == null){
      mirror = new ClientMirror();
    }
    mirror.setId(dto.getId());
    mirror.setName(dto.getName());
    mirror.setDni(dto.getDni());
    mirror.setActive(dto.isActive());
    clientMirrorRepository.save(mirror);
  }

  @Transactional
  public void delete(Long id){
    if(!clientMirrorRepository.existsById(id)){
      return;
    }
    clientMirrorRepository.deleteById(id);
  }


}
