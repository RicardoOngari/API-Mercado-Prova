package com.example.gerenciamentomercado.service;

import com.example.gerenciamentomercado.model.Categoria;
import com.example.gerenciamentomercado.model.Produto;
import com.example.gerenciamentomercado.repository.CategoriaRepository;
import com.example.gerenciamentomercado.repository.ProdutoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private Categoria categoriaComId(Long id) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome("Alimentos");
        return categoria;
    }

    @Test
    void deveSalvarProdutoComCategoriaExistente() {

        Categoria categoria = categoriaComId(1L);

        Categoria categoriaRecebida = new Categoria();
        categoriaRecebida.setId(1L);

        Produto produto = new Produto();
        produto.setNome("Arroz");
        produto.setPreco(new BigDecimal("25.90"));
        produto.setQuantidadeEstoque(10);
        produto.setCategoria(categoriaRecebida);

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(produtoRepository.save(any(Produto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Produto resultado = produtoService.salvar(produto);

        assertSame(categoria, resultado.getCategoria());
        verify(produtoRepository, times(1)).save(produto);
    }

    @Test
    void naoDeveSalvarProdutoSemCategoria() {

        Produto produto = new Produto();
        produto.setNome("Arroz");

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.salvar(produto));

        assertEquals(400, erro.getStatusCode().value());
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void naoDeveSalvarProdutoComCategoriaInexistente() {

        Categoria categoriaRecebida = new Categoria();
        categoriaRecebida.setId(99L);

        Produto produto = new Produto();
        produto.setNome("Arroz");
        produto.setCategoria(categoriaRecebida);

        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.salvar(produto));

        assertEquals(404, erro.getStatusCode().value());
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void deveAtualizarProduto() {

        Categoria categoria = categoriaComId(1L);

        Produto existente = new Produto();
        existente.setId(5L);
        existente.setNome("Arroz");
        existente.setPreco(new BigDecimal("25.90"));
        existente.setQuantidadeEstoque(10);
        existente.setCategoria(categoria);

        Categoria categoriaRecebida = new Categoria();
        categoriaRecebida.setId(1L);

        Produto dados = new Produto();
        dados.setNome("Arroz Integral");
        dados.setPreco(new BigDecimal("29.90"));
        dados.setQuantidadeEstoque(20);
        dados.setCategoria(categoriaRecebida);

        when(produtoRepository.findById(5L))
                .thenReturn(Optional.of(existente));

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(produtoRepository.save(any(Produto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Produto resultado = produtoService.atualizar(5L, dados);

        assertEquals("Arroz Integral", resultado.getNome());
        assertEquals(new BigDecimal("29.90"), resultado.getPreco());
        assertEquals(20, resultado.getQuantidadeEstoque());
    }

    @Test
    void naoDeveExcluirProdutoInexistente() {

        when(produtoRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.excluir(99L));

        assertEquals(404, erro.getStatusCode().value());
        verify(produtoRepository, never()).delete(any(Produto.class));
    }
}
