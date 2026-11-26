package com.bcsystems.bonds.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class FolioService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.MANDATORY)
    public String generarFolioPagare() {
        // Seed from existing live records only on first use. INSERT IGNORE also
        // makes concurrent first use safe; the counter row is then locked by UPDATE.
        jdbcTemplate.update("""
                INSERT IGNORE INTO folio_consecutivo (clave, ultimo_numero)
                SELECT 'PAGARE', COALESCE(MAX(numero), 0)
                FROM (
                    SELECT CAST(SUBSTRING(folio_pagare, 8) AS UNSIGNED) AS numero
                    FROM venta
                    WHERE folio_pagare REGEXP '^PAGARE-[0-9]+$'
                    UNION ALL
                    SELECT CAST(SUBSTRING(folio, 8) AS UNSIGNED) AS numero
                    FROM credito
                    WHERE folio REGEXP '^PAGARE-[0-9]+$'
                ) AS folios
                """);

        int filas = jdbcTemplate.update("""
                UPDATE folio_consecutivo
                SET ultimo_numero = ultimo_numero + 1
                WHERE clave = 'PAGARE'
                """);
        if (filas != 1) {
            throw new IllegalStateException("No se pudo incrementar el consecutivo de pagarés");
        }

        Long numero = jdbcTemplate.queryForObject("""
                SELECT ultimo_numero
                FROM folio_consecutivo
                WHERE clave = 'PAGARE'
                """, Long.class);
        if (numero == null) {
            throw new IllegalStateException("No se pudo obtener el consecutivo de pagarés");
        }

        return String.format(Locale.ROOT, "PAGARE-%05d", numero);
    }
}
