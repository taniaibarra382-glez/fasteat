package com.example.fasteattania.data.model;

import com.google.firebase.firestore.DocumentId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Orden {
    @DocumentId
    private String id = "";
    private String usuario_id = "";
    private String clienteNombre = "Estudiante Campus";
    private List<OrderItem> items = new ArrayList<>();
    private double total = 0.0;
    private String estatus = EstatusOrden.RECIBIDO;
    private long timestamp = System.currentTimeMillis();
    private double distanciaKm = 0.0;

    public Orden() {
        // Constructor vacío para Firestore
    }

    public Orden(String id, String usuario_id, String clienteNombre, List<OrderItem> items, double total, String estatus, long timestamp, double distanciaKm) {
        this.id = id != null ? id : "";
        this.usuario_id = usuario_id != null ? usuario_id : "";
        this.clienteNombre = clienteNombre != null ? clienteNombre : "Estudiante Campus";
        this.items = items != null ? items : new ArrayList<>();
        this.total = total;
        this.estatus = estatus != null ? estatus : EstatusOrden.RECIBIDO;
        this.timestamp = timestamp > 0 ? timestamp : System.currentTimeMillis();
        this.distanciaKm = distanciaKm;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsuario_id() { return usuario_id; }
    public void setUsuario_id(String usuario_id) { this.usuario_id = usuario_id; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Orden orden = (Orden) o;
        return Double.compare(orden.total, total) == 0 &&
                timestamp == orden.timestamp &&
                Double.compare(orden.distanciaKm, distanciaKm) == 0 &&
                Objects.equals(id, orden.id) &&
                Objects.equals(usuario_id, orden.usuario_id) &&
                Objects.equals(clienteNombre, orden.clienteNombre) &&
                Objects.equals(items, orden.items) &&
                Objects.equals(estatus, orden.estatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, usuario_id, clienteNombre, items, total, estatus, timestamp, distanciaKm);
    }
}
