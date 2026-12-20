package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.NotFoundException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class AccountServiceImpl implements AccountService {

	private final AccountRepository accountRepository;

    @Autowired(required = false)
    private TransactionRepository transactionRepository;

	public AccountServiceImpl(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
        
	}

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAll() {
        return accountRepository.findAll().stream().map(AccountMapper::toAccountDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getById(Long id) {
      return accountRepository.findById(id).map(AccountMapper:: toAccountDto).orElse(null);
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {
		Account account = new Account();
        copy(accountDto, account);
        Account saved = accountRepository.save(account);
        return AccountMapper.toAccountDto(saved);
    }

    @Override
    @Transactional
    public AccountDto update(AccountDto accountDto) {
        if(accountDto.getId() == null){
            return null;
        }
        Account account = accountRepository.findById(accountDto.getId()).orElse(null);
        if(account == null){
            return null;
        }
        ensureInitialAmountCanchance(account, accountDto.getInitialAmount());
        copy(accountDto, account);
        Account saved = accountRepository.save(account);
		return AccountMapper.toAccountDto(saved);
    }

    @Override
    @Transactional
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
       Account account = accountRepository.findById(id).orElse(null);
       if(account == null){
        return null;
       }
       if(partialAccountDto != null){
        account.setActive(partialAccountDto.isActive());
       }
       Account saved = accountRepository.save(account);
		return AccountMapper.toAccountDto(saved);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
    if(!accountRepository.existsById(id)){
        throw new NotFoundException("Cuenta no encontrada");
    }
    accountRepository.deleteById(id);
    }

    private void copy(AccountDto source, Account target){
        target.setNumber(source.getNumber());
        target.setType(source.getType());
        target.setInitialAmount(source.getInitialAmount());
        target.setClientId(source.getClientId());
        target.setActive(source.isActive());
    }

    private void ensureInitialAmountCanchance(Account account, double newInitialAmount){
        if(transactionRepository == null){
        }
        if(Double.compare(account.getInitialAmount(), newInitialAmount) == 0){
            return;
        }
        if(transactionRepository.countByAccountId(account.getId()) > 0){
            throw new IllegalArgumentException("No se puede cambiar el saldo inicial cuando la cuenta ya tiene movimientos");
        }
    }

}
