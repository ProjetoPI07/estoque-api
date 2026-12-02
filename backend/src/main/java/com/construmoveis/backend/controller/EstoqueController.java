package com.construmoveis.backend.controller;

import com.construmoveis.backend.dto.estoque.EstoqueRequestDTO;
import com.construmoveis.backend.dto.estoque.EstoqueResponseDTO;
import com.construmoveis.backend.dto.estoque.MovimentacaoRequestDTO;
import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorResponse;
import com.construmoveis.backend.entity.Estoque;
import com.construmoveis.backend.entity.EstoqueVendedor;
import com.construmoveis.backend.mapper.EstoqueMapper;
import com.construmoveis.backend.mapper.EstoqueVendedorMapper;
import com.construmoveis.backend.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/estoques")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public ResponseEntity<List<EstoqueResponseDTO>> listar() {
        List<Estoque> estoques = estoqueService.listarTodos();
        List<EstoqueResponseDTO> lista = new ArrayList<>();

        for (Estoque item : estoques) {
            lista.add(EstoqueMapper.toResponse(item));
        }

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/vendedor/{funcionarioId}")
    public ResponseEntity<List<EstoqueVendedorResponse>> listarPorVendedor(@PathVariable Integer funcionarioId) {
        List<EstoqueVendedor> estoquesVendedor = estoqueService.listarEstoquePorVendedor(funcionarioId);
        List<EstoqueVendedorResponse> lista = new ArrayList<>();

        for (EstoqueVendedor item : estoquesVendedor) {
            lista.add(EstoqueVendedorMapper.toResponseDTO(item));
        }

        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<EstoqueResponseDTO> cadastrar(
            @Valid @RequestBody EstoqueRequestDTO dto
    ) {
        Estoque estoque = new Estoque();
        estoque.setQuantidade(dto.getQuantidade());

        Estoque estoqueSalvo = estoqueService.cadastrarEstoque(estoque, dto.getIdPeca());
        return ResponseEntity.status(201).body(EstoqueMapper.toResponse(estoqueSalvo));
    }

    @PostMapping("/entrada")
    public ResponseEntity<EstoqueResponseDTO> registrarEntrada(
            @Valid @RequestBody MovimentacaoRequestDTO dto
    ) {
        Estoque atualizado = estoqueService.registrarEntrada(
                dto.getIdPeca(),
                dto.getQuantidade(),
                dto.getIdFuncionario()
        );
        return ResponseEntity.ok(EstoqueMapper.toResponse(atualizado));
    }

    @PostMapping("/saida")
    public ResponseEntity<EstoqueResponseDTO> registrarSaida(
            @Valid @RequestBody MovimentacaoRequestDTO dto
    ) {
        Estoque atualizado = estoqueService.registrarSaida(
                dto.getIdPeca(),
                dto.getQuantidade(),
                dto.getIdFuncionario()
        );
        return ResponseEntity.ok(EstoqueMapper.toResponse(atualizado));
    }

    @PostMapping("/transferir")
    public ResponseEntity<EstoqueResponseDTO> transferirParaVendedor(
            @Valid @RequestBody MovimentacaoRequestDTO dto
    ) {
        Estoque atualizado = estoqueService.transferirParaVendedor(
                dto.getIdPeca(),
                dto.getIdFuncionario(),
                dto.getQuantidade()
        );
        return ResponseEntity.ok(EstoqueMapper.toResponse(atualizado));
    }
}