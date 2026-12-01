package com.construmoveis.backend.controller;

import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorRequest;
import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorResponse;
import com.construmoveis.backend.service.EstoqueVendedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estoques-vendedores")
public class EstoqueVendedorController {

    private final EstoqueVendedorService estoqueVendedorService;

    public EstoqueVendedorController(
            EstoqueVendedorService estoqueVendedorService
    ) {
        this.estoqueVendedorService = estoqueVendedorService;
    }

    @PostMapping("/solicitar")
    public ResponseEntity<EstoqueVendedorResponse> solicitarPecas(
            @Valid @RequestBody EstoqueVendedorRequest dto
    ) {

        EstoqueVendedorResponse resposta =
                estoqueVendedorService.solicitarPecas(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/funcionario/{funcionarioId}")
    public ResponseEntity<List<EstoqueVendedorResponse>> listarPorFuncionario(
            @PathVariable Integer funcionarioId
    ) {

        List<EstoqueVendedorResponse> estoques =
                estoqueVendedorService.listarPorFuncionario(funcionarioId);

        return ResponseEntity.ok(estoques);
    }
}
