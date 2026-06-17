package com.example.repasoreactivo.controller;

import com.example.repasoreactivo.dto.ProductoDto;
import com.example.repasoreactivo.service.ProductoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bloqueante/productos")
public class ProductoBloqueanteController {

    private final ProductoService service;

    public ProductoBloqueanteController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductoDto> listar() {
        return service.listarBloqueanteConStreams();
    }
}
