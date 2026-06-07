package com.example.userservice.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CodigoCacheService {

    private static final long EXPIRACAO_MS = 5 * 60 * 1000L; // 5 minutos

    private record CacheEntry(String codigo, Instant criadoEm) {}

    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public void salvar(String email, String codigo) {
        cache.put(email, new CacheEntry(codigo, Instant.now()));
    }

    public String buscar(String email) {
        CacheEntry entry = cache.get(email);
        if (entry == null) return null;
        if (isExpirado(entry)) {
            cache.remove(email);
            return null;
        }
        return entry.codigo();
    }

    public void remover(String email) {
        cache.remove(email);
    }

    private boolean isExpirado(CacheEntry entry) {
        return Instant.now().toEpochMilli() - entry.criadoEm().toEpochMilli() > EXPIRACAO_MS;
    }

    /** Limpa entradas expiradas a cada minuto */
    @Scheduled(fixedRate = 60_000)
    public void limparExpirados() {
        Iterator<Map.Entry<String, CacheEntry>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            if (isExpirado(it.next().getValue())) {
                it.remove();
            }
        }
    }
}
