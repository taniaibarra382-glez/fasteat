package com.example.fasteattania.data.model;

import com.google.firebase.firestore.DocumentId;
import java.util.Objects;

public class MenuItem {
    @DocumentId
    private String id = "";
    private String nombre = "";
    private String descripcion = "";
    private double precio = 0.0;
    private String foto_url = "";
    private boolean disponible = true;
    private String categoria = "Comidas";

    public MenuItem() {
        // Constructor vacío para Firestore
    }

    public MenuItem(String id, String nombre, String descripcion, double precio, String foto_url, boolean disponible, String categoria) {
        this.id = id != null ? id : "";
        this.nombre = nombre != null ? nombre : "";
        this.descripcion = descripcion != null ? descripcion : "";
        this.precio = precio;
        this.foto_url = foto_url != null ? foto_url : "";
        this.disponible = disponible;
        this.categoria = categoria != null ? categoria : "Comidas";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getFoto_url() { return foto_url; }
    public void setFoto_url(String foto_url) { this.foto_url = foto_url; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuItem menuItem = (MenuItem) o;
        return Double.compare(menuItem.precio, precio) == 0 &&
                disponible == menuItem.disponible &&
                Objects.equals(id, menuItem.id) &&
                Objects.equals(nombre, menuItem.nombre) &&
                Objects.equals(descripcion, menuItem.descripcion) &&
                Objects.equals(foto_url, menuItem.foto_url) &&
                Objects.equals(categoria, menuItem.categoria);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, descripcion, precio, foto_url, disponible, categoria);
    }
}
