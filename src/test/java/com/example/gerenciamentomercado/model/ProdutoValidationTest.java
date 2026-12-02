package com.example.gerenciamentomercado.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void criarValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Produto produtoValido() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Alimentos");

        Produto produto = new Produto();
        produto.setNome("Arroz");
        produto.setPreco(new BigDecimal("25.90"));
        produto.setQuantidadeEstoque(10);
        produto.setCategoria(categoria);
        return produto;
    }

    @Test
    void deveAceitarProdutoValido() {

        Set<ConstraintViolation<Produto>> erros = validator.validate(produtoValido());

        assertTrue(erros.isEmpty());
    }

    @Test
    void naoDeveAceitarNomeEmBranco() {

        Produto produto = produtoValido();
        produto.setNome("");

        Set<ConstraintViolation<Produto>> erros = validator.validate(produto);

        assertFalse(erros.isEmpty());
    }

    @Test
    void naoDeveAceitarPrecoZero() {

        Produto produto = produtoValido();
        produto.setPreco(BigDecimal.ZERO);

        Set<ConstraintViolation<Produto>> erros = validator.validate(produto);

        assertFalse(erros.isEmpty());
    }

    @Test
    void naoDeveAceitarEstoqueNegativo() {

        Produto produto = produtoValido();
        produto.setQuantidadeEstoque(-1);

        Set<ConstraintViolation<Produto>> erros = validator.validate(produto);

        assertFalse(erros.isEmpty());
    }
}
