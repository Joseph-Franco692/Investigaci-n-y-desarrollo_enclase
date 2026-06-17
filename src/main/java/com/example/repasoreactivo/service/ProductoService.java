package com.example.repasoreactivo.service;

import com.example.repasoreactivo.dto.ProductoDto;
import com.example.repasoreactivo.model.Producto;
import com.example.repasoreactivo.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<ProductoDto> listarBloqueanteConStreams() {
        List<Producto> productos = repository.findAll().collectList().block();
        if (productos == null) return List.of();

        return productos.stream()
                .filter(p -> p.getPrecio() > 20.0)
                .map(p -> new ProductoDto(
                        p.getId(),
                        p.getNombre().toUpperCase(),
                        p.getPrecio(),
                        p.getPrecio() > 100.0 ? "PREMIUM" : "ESTÁNDAR"
                ))
                .collect(Collectors.toList());
    }

    public Flux<ProductoDto> listarReactivo() {
        return repository.findAll()
                .filter(p -> p.getPrecio() > 20.0)
                .map(p -> new ProductoDto(
                        p.getId(),
                        p.getNombre().toUpperCase(),
                        p.getPrecio(),
                        p.getPrecio() > 100.0 ? "PREMIUM" : "ESTÁNDAR"
                ));
    }

    public Mono<ProductoDto> buscarPorId(Long id) {
        return repository.findById(id)
                .map(p -> new ProductoDto(
                        p.getId(),
                        p.getNombre().toUpperCase(),
                        p.getPrecio(),
                        p.getPrecio() > 100.0 ? "PREMIUM" : "ESTÁNDAR"
                ));
    }
}
