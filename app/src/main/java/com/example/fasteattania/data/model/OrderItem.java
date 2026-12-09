package com.example.fasteattania.data.model;

import java.util.Objects;

public class OrderItem {
    private String menuItemId = "";
    private String nombre = "";
    private double precioUnitario = 0.0;
    private int cantidad = 1;

    public OrderItem() {
        // Constructor vacío para Firestore
    }

    public OrderItem(String menuItemId, String nombre, double precioUnitario, int cantidad) {
        this.menuItemId = menuItemId != null ? menuItemId : "";
        this.nombre = nombre != null ? nombre : "";
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public String getMenuItemId() { return menuItemId; }
    public void setMenuItemId(String menuItemId) { this.menuItemId = menuItemId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getSubtotal() {
        return precioUnitario * cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Double.compare(orderItem.precioUnitario, precioUnitario) == 0 &&
                cantidad == orderItem.cantidad &&
                Objects.equals(menuItemId, orderItem.menuItemId) &&
                Objects.equals(nombre, orderItem.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(menuItemId, nombre, precioUnitario, cantidad);
    }
}
