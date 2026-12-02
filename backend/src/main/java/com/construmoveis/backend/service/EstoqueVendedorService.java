package com.construmoveis.backend.service;

import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorRequest;
import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorResponse;
import com.construmoveis.backend.entity.Estoque;
import com.construmoveis.backend.entity.EstoqueVendedor;
import com.construmoveis.backend.entity.Funcionario;
import com.construmoveis.backend.entity.Peca;
import com.construmoveis.backend.exception.EstoqueInsuficienteException;
import com.construmoveis.backend.exception.EstoqueNaoEncontradoException;
import com.construmoveis.backend.exception.FuncionarioNaoExiste;
import com.construmoveis.backend.exception.PecaNaoExisteException;
import com.construmoveis.backend.exception.QuantidadeInvalidaException;
import com.construmoveis.backend.mapper.EstoqueVendedorMapper;
import com.construmoveis.backend.repository.EstoqueRepository;
import com.construmoveis.backend.repository.EstoqueVendedorRepository;
import com.construmoveis.backend.repository.FuncionarioRepository;
import com.construmoveis.backend.repository.PecaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EstoqueVendedorService {

    private final EstoqueVendedorRepository estoqueVendedorRepository;
    private final EstoqueRepository estoqueRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final PecaRepository pecaRepository;

    public EstoqueVendedorService(
            EstoqueVendedorRepository estoqueVendedorRepository,
            EstoqueRepository estoqueRepository,
            FuncionarioRepository funcionarioRepository,
            PecaRepository pecaRepository
    ) {
        this.estoqueVendedorRepository = estoqueVendedorRepository;
        this.estoqueRepository = estoqueRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.pecaRepository = pecaRepository;
    }

    @Transactional
    public EstoqueVendedorResponse solicitarPecas(
            EstoqueVendedorRequest dto
    ) {
        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new QuantidadeInvalidaException();
        }
        Optional<Funcionario> funcionarioOptional =
                funcionarioRepository.findById(dto.getFuncionarioId());

        if (funcionarioOptional.isEmpty()) {
            throw new FuncionarioNaoExiste();
        }

        Funcionario funcionario = funcionarioOptional.get();
        Optional<Peca> pecaOptional =
                pecaRepository.findById(dto.getPecaId());

        if (pecaOptional.isEmpty()) {
            throw new PecaNaoExisteException();
        }

        Peca peca = pecaOptional.get();

        Optional<Estoque> estoqueOptional = estoqueRepository.findByPeca_Id(peca.getId());

        if (estoqueOptional.isEmpty()) {
            throw new EstoqueNaoEncontradoException();
        }

        Estoque estoqueCentral = estoqueOptional.get();

        if (estoqueCentral.getQuantidade() < dto.getQuantidade()) {
            throw new EstoqueInsuficienteException();
        }

        Optional<EstoqueVendedor> estoqueVendedorOptional =
                estoqueVendedorRepository
                        .findByFuncionario_IdAndPeca_Id(
                                funcionario.getId(),
                                peca.getId()
                        );
        EstoqueVendedor estoqueVendedor;

        if (estoqueVendedorOptional.isPresent()) {
            estoqueVendedor = estoqueVendedorOptional.get();
            estoqueVendedor.setQuantidade(
                    estoqueVendedor.getQuantidade() + dto.getQuantidade()
            );

        } else {
            estoqueVendedor = new EstoqueVendedor();
            estoqueVendedor.setFuncionario(funcionario);
            estoqueVendedor.setPeca(peca);
            estoqueVendedor.setQuantidade(dto.getQuantidade());
        }

        estoqueCentral.setQuantidade(
                estoqueCentral.getQuantidade() - dto.getQuantidade()
        );

        estoqueRepository.save(estoqueCentral);
        estoqueVendedorRepository.save(estoqueVendedor);
        return EstoqueVendedorMapper.toResponseDTO(estoqueVendedor);
    }

    public List<EstoqueVendedorResponse> listarPorFuncionario(
            Integer funcionarioId
    ) {

        List<EstoqueVendedor> estoques =
                estoqueVendedorRepository.findByFuncionario_Id(funcionarioId);
        List<EstoqueVendedorResponse> respostas = new ArrayList<>();
        for (EstoqueVendedor estoque : estoques) {
            respostas.add(
                    EstoqueVendedorMapper.toResponseDTO(estoque)
            );
        }
        return respostas;
    }
}