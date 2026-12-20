package com.devsu.hackerearth.backend.client.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.client.model.dto.ClientSyncMesagge;


/** Sirve para notifcar a cuentas cuando el cliente es dado de alta **/
@Component
public class ClientSyncPublisher {

  private static final Logger log = LoggerFactory.getLogger(ClientSyncPublisher.class);

  private final RestTemplate restTemplate;
  private final String accountServiceUrl;
  private final boolean enabled;

  public ClientSyncPublisher(RestTemplate restTemplate,
    @Value("${client.account-service-url:http://127.0.0.1:8000}") String accountServiceUrl,
    @Value("${client.sync.enabled:true}")boolean enabled){
    this.restTemplate = restTemplate;
    this.accountServiceUrl = accountServiceUrl;
    this.enabled = enabled;
  }

  @Async("clientSyncExecutor")
  public void publishUpsert(ClientSyncMesagge message){
    if (!enabled || message == null || message.getId() == null) {
      return;
    }
    try{
      restTemplate.postForEntity(accountServiceUrl + "api/internal/clients", message, Void.class);
    }catch(RuntimeException ex){
      log.warn("No se logro sincronizar el cliente {}:{}", message.getId(), ex.getMessage());
    }
  }

  @Async("clientSyncExecutor")
  public void publishDelete(Long clientId){
    if(!enabled || clientId == null){
      return;
    }
    try{
      restTemplate.delete(accountServiceUrl + "api/internal/clients", clientId);
    }catch (RuntimeException ex){
      log.warn("No se logro eliminar el cliente {}:{}", clientId, ex.getMessage());
    }
  }
}

