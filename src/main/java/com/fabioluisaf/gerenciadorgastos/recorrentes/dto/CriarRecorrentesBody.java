package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarRecorrentesBody(

    @NotEmpty
    @Size(max = 100)
    List<@NotNull @Valid SalvarRecorrenteBody> recorrentes,

    UUID grupoParaExcluirId
) {
}
