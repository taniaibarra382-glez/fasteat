package com.example.fasteattania.ui.viewmodel;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.fasteattania.data.model.EstatusOrden;
import com.example.fasteattania.data.model.MenuItem;
import com.example.fasteattania.data.model.Orden;
import com.example.fasteattania.data.model.OrderItem;
import com.example.fasteattania.data.repository.FastEatRepository;
import com.example.fasteattania.location.GeofenceHelper;
import com.example.fasteattania.location.GeofenceResult;
import com.example.fasteattania.notification.NotificationHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FastEatViewModel extends AndroidViewModel {

    private final FastEatRepository repository;
    private final GeofenceHelper geofenceHelper;

    private final MutableLiveData<String> userRoleLiveData = new MutableLiveData<>("Estudiante");
    private final MutableLiveData<String> selectedCategoryLiveData = new MutableLiveData<>("Todos");
    private final MutableLiveData<String> kitchenFilterLiveData = new MutableLiveData<>("Todos");
    private final MutableLiveData<Map<String, OrderItem>> cartMapLiveData = new MutableLiveData<>(new HashMap<>());
    private final MutableLiveData<GeofenceResult> geofenceResultLiveData = new MutableLiveData<>(
            new GeofenceResult(0.45, true, true)
    );
    private final MutableLiveData<Boolean> simulateLocationLiveData = new MutableLiveData<>(true);
    private final MutableLiveData<String> toastEvent = new MutableLiveData<>();

    private final Map<String, String> previousStatuses = new HashMap<>();

    public FastEatViewModel(@NonNull Application application) {
        super(application);
        repository = new FastEatRepository();
        geofenceHelper = new GeofenceHelper(application);

        updateLocation();

        // Observe orders to trigger local push notifications when status changes to LISTO
        repository.getOrdenesLiveData().observeForever(new Observer<List<Orden>>() {
            @Override
            public void onChanged(List<Orden> orderList) {
                if (orderList == null) return;
                for (Orden orden : orderList) {
                    String prev = previousStatuses.get(orden.getId());
                    if (prev != null && !prev.equals(orden.getEstatus())) {
                        if (EstatusOrden.LISTO.equalsIgnoreCase(orden.getEstatus())) {
                            NotificationHelper.showOrderStatusNotification(
                                    getApplication(),
                                    orden.getId(),
                                    orden.getEstatus()
                            );
                        }
                    }
                    previousStatuses.put(orden.getId(), orden.getEstatus());
                }
            }
        });
    }

    public LiveData<List<MenuItem>> getMenuItems() {
        return repository.getMenuItemsLiveData();
    }

    public LiveData<List<Orden>> getOrdenes() {
        return repository.getOrdenesLiveData();
    }

    public LiveData<String> getUserRole() { return userRoleLiveData; }
    public LiveData<String> getSelectedCategory() { return selectedCategoryLiveData; }
    public LiveData<String> getKitchenFilter() { return kitchenFilterLiveData; }
    public LiveData<Map<String, OrderItem>> getCartMap() { return cartMapLiveData; }
    public LiveData<GeofenceResult> getGeofenceResult() { return geofenceResultLiveData; }
    public LiveData<Boolean> getSimulateLocation() { return simulateLocationLiveData; }
    public LiveData<String> getToastEvent() { return toastEvent; }

    public void setUserRole(String role) {
        userRoleLiveData.setValue(role);
    }

    public void setCategoryFilter(String category) {
        selectedCategoryLiveData.setValue(category);
    }

    public void setKitchenFilter(String filter) {
        kitchenFilterLiveData.setValue(filter);
    }

    public void toggleSimulateLocation(boolean enabled) {
        simulateLocationLiveData.setValue(enabled);
        updateLocation();
    }

    public void updateLocation() {
        Boolean sim = simulateLocationLiveData.getValue();
        boolean simulate = sim != null ? sim : true;
        geofenceHelper.fetchCurrentLocation(simulate, geofenceResultLiveData::setValue);
    }

    public void addToCart(MenuItem menuItem) {
        Map<String, OrderItem> currentMap = cartMapLiveData.getValue();
        Map<String, OrderItem> newMap = currentMap != null ? new HashMap<>(currentMap) : new HashMap<>();

        OrderItem existing = newMap.get(menuItem.getId());
        if (existing != null) {
            existing.setCantidad(existing.getCantidad() + 1);
        } else {
            newMap.put(menuItem.getId(), new OrderItem(
                    menuItem.getId(),
                    menuItem.getNombre(),
                    menuItem.getPrecio(),
                    1
            ));
        }
        cartMapLiveData.setValue(newMap);
        emitToast("Agregado a tu carrito: " + menuItem.getNombre());
    }

    public void removeFromCart(String menuItemId) {
        Map<String, OrderItem> currentMap = cartMapLiveData.getValue();
        if (currentMap == null) return;
        Map<String, OrderItem> newMap = new HashMap<>(currentMap);

        OrderItem existing = newMap.get(menuItemId);
        if (existing == null) return;

        if (existing.getCantidad() > 1) {
            existing.setCantidad(existing.getCantidad() - 1);
        } else {
            newMap.remove(menuItemId);
        }
        cartMapLiveData.setValue(newMap);
    }

    public void deleteFromCart(String menuItemId) {
        Map<String, OrderItem> currentMap = cartMapLiveData.getValue();
        if (currentMap == null) return;
        Map<String, OrderItem> newMap = new HashMap<>(currentMap);
        newMap.remove(menuItemId);
        cartMapLiveData.setValue(newMap);
    }

    public void clearCart() {
        cartMapLiveData.setValue(new HashMap<>());
    }

    public double getCartTotal() {
        Map<String, OrderItem> map = cartMapLiveData.getValue();
        if (map == null) return 0.0;
        double total = 0.0;
        for (OrderItem item : map.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getCartItemCount() {
        Map<String, OrderItem> map = cartMapLiveData.getValue();
        if (map == null) return 0;
        int count = 0;
        for (OrderItem item : map.values()) {
            count += item.getCantidad();
        }
        return count;
    }

    public void enviarPedido(String clienteNombre) {
        Map<String, OrderItem> map = cartMapLiveData.getValue();
        List<OrderItem> itemsList = map != null ? new ArrayList<>(map.values()) : new ArrayList<>();
        if (itemsList.isEmpty()) {
            emitToast("El carrito está vacío.");
            return;
        }

        GeofenceResult geo = geofenceResultLiveData.getValue();
        if (geo != null && !geo.isWithinGeofence()) {
            emitToast("⚠️ Estás a " + geo.getDistanceKm() + " km. Debes estar a menos de 3 km del campus para pedir.");
            return;
        }

        String nombreFinal = (clienteNombre != null && !clienteNombre.trim().isEmpty())
                ? clienteNombre.trim()
                : "Estudiante Campus";
        double dist = geo != null ? geo.getDistanceKm() : 0.0;

        Orden orden = new Orden(
                "",
                "",
                nombreFinal,
                itemsList,
                getCartTotal(),
                EstatusOrden.RECIBIDO,
                System.currentTimeMillis(),
                dist
        );

        repository.crearOrden(orden, (success, orderId) -> {
            if (success) {
                clearCart();
                emitToast("🎉 ¡Pedido #" + orderId + " enviado con éxito!");
            } else {
                emitToast("Error enviando la orden. Inténtalo de nuevo.");
            }
        });
    }

    public void avanzarEstatusOrden(Orden orden) {
        if (orden == null) return;
        String nextStatus = EstatusOrden.getNextStatus(orden.getEstatus());
        if (nextStatus == null) return;

        repository.actualizarEstatusOrden(orden.getId(), nextStatus, success -> {
            if (success) {
                if (EstatusOrden.LISTO.equalsIgnoreCase(nextStatus)) {
                    NotificationHelper.showOrderStatusNotification(
                            getApplication(),
                            orden.getId(),
                            nextStatus
                    );
                }
                emitToast("Pedido #" + orden.getId() + " actualizado a " + EstatusOrden.getDisplayName(nextStatus));
            }
        });
    }

    public void toggleDisponibilidadMenuItem(MenuItem item) {
        if (item == null) return;
        item.setDisponible(!item.isDisponible());
        repository.guardarMenuItem(item, success -> {
            if (success) {
                String stateStr = item.isDisponible() ? "Disponible" : "Agotado";
                emitToast(item.getNombre() + " marcado como " + stateStr);
            }
        });
    }

    public void guardarNuevoMenuItem(String nombre, String descripcion, double precio, String categoria, Uri imagenUri) {
        if (nombre == null || nombre.trim().isEmpty() || precio <= 0) {
            emitToast("Ingresa un nombre y precio válidos.");
            return;
        }

        if (imagenUri != null) {
            emitToast("Subiendo imagen a Firebase Storage...");
            repository.subirImagenPlatillo(imagenUri, new FastEatRepository.OnImageUploadedListener() {
                @Override
                public void onSuccess(String downloadUrl) {
                    MenuItem nuevoItem = new MenuItem(
                            "",
                            nombre.trim(),
                            descripcion != null ? descripcion.trim() : "",
                            precio,
                            downloadUrl,
                            true,
                            categoria != null ? categoria : "Comidas"
                    );
                    repository.guardarMenuItem(nuevoItem, success -> {
                        if (success) emitToast("Platillo '" + nombre + "' guardado con foto.");
                    });
                }

                @Override
                public void onError(Exception e) {
                    emitToast("Error al subir imagen. Guardando con imagen predeterminada.");
                    guardarItemConUrlDefault(nombre, descripcion, precio, categoria);
                }
            });
        } else {
            guardarItemConUrlDefault(nombre, descripcion, precio, categoria);
        }
    }

    private void guardarItemConUrlDefault(String nombre, String descripcion, double precio, String categoria) {
        MenuItem nuevoItem = new MenuItem(
                "",
                nombre.trim(),
                descripcion != null ? descripcion.trim() : "",
                precio,
                "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400",
                true,
                categoria != null ? categoria : "Comidas"
        );
        repository.guardarMenuItem(nuevoItem, success -> {
            if (success) {
                emitToast("Platillo '" + nombre + "' agregado al menú.");
            }
        });
    }

    private void emitToast(String msg) {
        toastEvent.setValue(msg);
    }
}
