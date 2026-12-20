package com.devsu.hackerearth.backend.account.service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.domain.BalancePolicy;
import com.devsu.hackerearth.backend.account.exception.NotFoundException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.ClientMirror;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.ClientMirrorRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private AccountRepository accountRepository;

    @Autowired(required = false)
    private ClientMirrorRepository clientMirrorRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAll() {
        return transactionRepository.findAll().stream().map(AccountMapper::toTransactionDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto getById(Long id) {
    return transactionRepository.findById(id).map(AccountMapper::toTransactionDto).orElse(null);
    }


    @Override
    @Transactional
    public TransactionDto create(TransactionDto transactionDto) {
     if(transactionDto.getAccountId() ==null){
        throw new IllegalArgumentException("La cuenta es obligatoria");
     }
     Account account = lockAccount(transactionDto.getAccountId());
     ensureActive(account);
     Date date = transactionDto.getDate();
     if(date == null){
        date = new Date();
     }
     String type = resolveType(transactionDto.getType(), transactionDto.getAmount());
     Transaction transaction = new Transaction(date,type, transactionDto.getAmount(), 0d, account.getId());
     Transaction saved = transactionRepository.save(transaction);
     recompute(account);
    return AccountMapper.toTransactionDto(saved);
    }




    @Override
    @Transactional(readOnly = true)
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        List<Transaction> transactions = transactionRepository.findByAccountClientIdAndDateBetween(clientId, startOfday(dateTransactionStart), endOfday(dateTransactionEnd));
        Map<Long, Account> accounts = accountRepository.findAllById(transactions.stream()
                 .map(Transaction::getAccountId)
                 .collect(Collectors.toSet()))
                 .stream()
                 .collect(Collectors.toMap(Account::getId, Function.identity()));
        String clientName = resolveClientName(clientId);
        return transactions.stream()
                 .map(transaction -> AccountMapper.toStatement(transaction, accounts.get(transaction.getAccountId()), clientName))
                 .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto getLastByAccountId(Long accountId) {
        return transactionRepository.findFirstByAccountIdOrderByDateDescIdDesc(accountId).map(AccountMapper::toTransactionDto).orElse(null);
    }

    private void recompute(Account account) {
        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByDateAscIdAsc(account.getId());
        double running = account.getInitialAmount();
        for (Transaction transaction : transactions) {
            running = BalancePolicy.apply(running, transaction.getAmount());
            transaction.setBalance(running);
        }
    }

    private Account lockAccount(Long id) {
        Account account = accountRepository.findByIdForUpdate(id).orElse(null);
        if (account == null) {
            throw new NotFoundException("Cuenta no encontrada");
        }
        return account;
    }

    private void ensureActive(Account account) {
        if (!account.isActive()) {
            throw new IllegalArgumentException("La cuenta no esta activa");
        }
    }

    private String resolveType(String type, double amount) {
        if (type != null && !type.isBlank()) {
            return type;
        }
        if (amount >= 0) {
            return "Deposito";
        }
        return "Retiro";
    }

    private String resolveClientName(Long clientId) {
        if (clientMirrorRepository == null || clientId == null) {
            return String.valueOf(clientId);
        }
        return clientMirrorRepository.findById(clientId)
                .map(ClientMirror::getName)
                .filter(name -> name != null && !name.isBlank())
                .orElse(String.valueOf(clientId));
    }

    private Date startOfday(Date date) {
        Calendar calendar = utcCalendar(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    private Date endOfday(Date date) {
        Calendar calendar = utcCalendar(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    private Calendar utcCalendar(Date date) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(date);
        return calendar;
    }

}
