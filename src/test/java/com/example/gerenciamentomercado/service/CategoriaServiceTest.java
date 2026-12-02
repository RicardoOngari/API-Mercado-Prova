package com.example.gerenciamentomercado.service;

import com.example.gerenciamentomercado.model.Categoria;
import com.example.gerenciamentomercado.model.Produto;
import com.example.gerenciamentomercado.repository.CategoriaRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deveSalvarCategoria() {

        Categoria categoria = new Categoria();
        categoria.setNome("Bebidas");

        when(categoriaRepository.save(any(Categoria.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Categoria resultado = categoriaService.salvar(categoria);

        assertEquals("Bebidas", resultado.getNome());
        verify(categoriaRepository, times(1)).save(categoria);
    }

    @Test
    void deveBuscarCategoriaPorId() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Bebidas");

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        Categoria resultado = categoriaService.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
    }

    @Test
    void naoDeveBuscarCategoriaInexistente() {

        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> categoriaService.buscarPorId(99L));

        assertEquals(404, erro.getStatusCode().value());
    }

    @Test
    void deveExcluirCategoriaSemProdutos() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        categoriaService.excluir(1L);

        verify(categoriaRepository, times(1)).delete(categoria);
    }

    @Test
    void naoDeveExcluirCategoriaComProdutos() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.getProdutos().add(new Produto());

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> categoriaService.excluir(1L));

        assertEquals(400, erro.getStatusCode().value());
        verify(categoriaRepository, never()).delete(any(Categoria.class));
    }
}
