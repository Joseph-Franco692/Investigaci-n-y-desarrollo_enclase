package com.example.repasoreactivo.dto;

public class ProductoDto {
    private Long id;
    private String nombre;
    private double precio;
    private String categoriaPrecio;

    public ProductoDto() {
    }

    public ProductoDto(Long id, String nombre, double precio, String categoriaPrecio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.categoriaPrecio = categoriaPrecio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getCategoriaPrecio() {
        return categoriaPrecio;
    }

    public void setCategoriaPrecio(String categoriaPrecio) {
        this.categoriaPrecio = categoriaPrecio;
    }
}
