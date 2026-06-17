package com.example.repasoreactivo.controller;

import com.example.repasoreactivo.dto.ProductoDto;
import com.example.repasoreactivo.service.ProductoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/reactivo/productos")
public class ProductoReactivoController {
 
    private final ProductoService service;
 
    public ProductoReactivoController(ProductoService service) {
        this.service = service;
    }
 
    @GetMapping
    public Flux<ProductoDto> listar() {
        return service.listarReactivo();
    }
 
    @GetMapping("/{id}")
    public Mono<ProductoDto> porId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}
