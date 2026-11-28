package com.fabioluisaf.gerenciadorgastos.contas.identidade;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;

public interface ProvedorIdentidade {

	Optional<IdentidadeExterna> identificar(HttpServletRequest request);
}
