package com.devsu.hackerearth.backend.client.service;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.ClientSyncMesagge;

public class ClientMapper {

  private ClientMapper() {
  }



static ClientDto toDto(Client client){
  return new ClientDto(client.getId(), client.getDni(),client.getName(), client.getPassword(),
  client.getGender(), client.getAge(), client.getAddress(),client.getPhone(),client.isActive());
}

static void copy(ClientDto source, Client target){
  target.setDni(source.getDni());
  target.setName(source.getName());
  target.setPassword(source.getPassword());
  target.setGender(source.getGender());
  target.setAge(source.getAge());
  target.setAddress(source.getAddress());
  target.setPhone(source.getPhone());
  target.setActive(source.isActive());
}

static ClientSyncMesagge toSyncMessage(Client client){
  return new ClientSyncMesagge(client.getId(),client.getName(),client.getDni(),client.isActive());
}
}
