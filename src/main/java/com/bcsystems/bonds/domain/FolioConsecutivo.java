package com.bcsystems.bonds.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "folio_consecutivo")
@Getter
@Setter
@NoArgsConstructor
public class FolioConsecutivo {

    @Id
    @Column(length = 50, nullable = false)
    private String clave;

    @Column(name = "ultimo_numero", nullable = false)
    private Long ultimoNumero;
}
