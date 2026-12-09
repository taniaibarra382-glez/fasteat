package com.example.fasteattania.data.repository;

import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.fasteattania.data.model.MenuItem;
import com.example.fasteattania.data.model.Orden;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FastEatRepository {

    private static final String TAG = "FastEatRepository";

    private FirebaseFirestore firestore;
    private FirebaseStorage firebaseStorage;
    private boolean isFirebaseAvailable = false;

    private final MutableLiveData<List<MenuItem>> menuItemsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Orden>> ordenesLiveData = new MutableLiveData<>(new ArrayList<>());

    public interface OnOrderCallback {
        void onComplete(boolean success, String orderId);
    }

    public interface OnResultCallback {
        void onComplete(boolean success);
    }

    public interface OnImageUploadedListener {
        void onSuccess(String downloadUrl);
        void onError(Exception e);
    }

    public FastEatRepository() {
        try {
            if (FirebaseApp.getApps(FirebaseApp.getInstance().getApplicationContext()).size() > 0) {
                firestore = FirebaseFirestore.getInstance();
                firebaseStorage = FirebaseStorage.getInstance();
                isFirebaseAvailable = true;
                Log.d(TAG, "Firebase Firestore y Firebase Storage inicializados correctamente.");
            }
        } catch (Exception e) {
            Log.w(TAG, "Firebase no configurado en el dispositivo. Usando almacenamiento local reactivo.", e);
            isFirebaseAvailable = false;
        }

        if (isFirebaseAvailable && firestore != null) {
            listenToMenu();
            listenToOrdenes();
        } else {
            loadInitialLocalMenu();
        }
    }

    public LiveData<List<MenuItem>> getMenuItemsLiveData() {
        return menuItemsLiveData;
    }

    public LiveData<List<Orden>> getOrdenesLiveData() {
        return ordenesLiveData;
    }

    private void listenToMenu() {
        if (firestore == null) return;
        firestore.collection("menu_items")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error leyendo menu_items de Firestore", error);
                        List<MenuItem> current = menuItemsLiveData.getValue();
                        if (current == null || current.isEmpty()) loadInitialLocalMenu();
                        return;
                    }

                    if (snapshot != null && !snapshot.isEmpty()) {
                        List<MenuItem> items = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            if (item != null) {
                                item.setId(doc.getId());
                                items.add(item);
                            }
                        }
                        menuItemsLiveData.setValue(items);
                    } else {
                        seedFirestoreMenu();
                    }
                });
    }

    private void listenToOrdenes() {
        if (firestore == null) return;
        firestore.collection("ordenes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error leyendo ordenes de Firestore", error);
                        return;
                    }

                    if (snapshot != null) {
                        List<Orden> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            Orden orden = doc.toObject(Orden.class);
                            if (orden != null) {
                                orden.setId(doc.getId());
                                list.add(orden);
                            }
                        }
                        ordenesLiveData.setValue(list);
                    }
                });
    }

    private void seedFirestoreMenu() {
        List<MenuItem> defaultItems = getSeedMenuItems();
        menuItemsLiveData.setValue(defaultItems);
        if (isFirebaseAvailable && firestore != null) {
            for (MenuItem item : defaultItems) {
                firestore.collection("menu_items").document(item.getId()).set(item);
            }
        }
    }

    private void loadInitialLocalMenu() {
        List<MenuItem> current = menuItemsLiveData.getValue();
        if (current == null || current.isEmpty()) {
            menuItemsLiveData.setValue(getSeedMenuItems());
        }
    }

    private List<MenuItem> getSeedMenuItems() {
        return Arrays.asList(
                new MenuItem(
                        "menu_1",
                        "Chilaquiles Verdes con Pollo",
                        "Totopos bañados en salsa verde casera, crema, queso fresco, cebolla y pechuga deshebrada.",
                        65.0,
                        "https://images.unsplash.com/photo-1599974579688-8dbdd335c77f?w=400",
                        true,
                        "Desayunos"
                ),
                new MenuItem(
                        "menu_2",
                        "Torta de Lomo Adobado",
                        "Pan de leña con lomo de cerdo adobado, queso manchego fundido, aguacate y jitomate.",
                        55.0,
                        "https://images.unsplash.com/photo-1509722747041-616f39b57569?w=400",
                        true,
                        "Comidas"
                ),
                new MenuItem(
                        "menu_3",
                        "Burrito de Carne Asada",
                        "Tortilla grande de harina, carne asada al carbón, frijoles refritos y queso Oaxaca.",
                        60.0,
                        "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=400",
                        true,
                        "Comidas"
                ),
                new MenuItem(
                        "menu_4",
                        "Club Sándwich Pollo y Tocino",
                        "Pan integral con pollo a la plancha, tocino crujiente, queso cheddar, lechuga y papas fritas.",
                        75.0,
                        "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=400",
                        true,
                        "Comidas"
                ),
                new MenuItem(
                        "menu_5",
                        "Café Americano Frío (Cold Brew)",
                        "Café de grano 100% arábigo infusionado en frío durante 18 horas.",
                        35.0,
                        "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=400",
                        true,
                        "Bebidas"
                ),
                new MenuItem(
                        "menu_6",
                        "Smoothie de Frutos Rojos",
                        "Mezcla natural de fresas, zarzamoras, arándanos y yogur griego sin azúcar.",
                        45.0,
                        "https://images.unsplash.com/photo-1553530666-ba11a7da3888?w=400",
                        true,
                        "Bebidas"
                ),
                new MenuItem(
                        "menu_7",
                        "Muffin de Chispas de Chocolate",
                        "Horneado diariamente, suave y cargado de chispas de chocolate semi-amargo.",
                        30.0,
                        "https://images.unsplash.com/photo-1607958996333-41aef7caefaa?w=400",
                        true,
                        "Snacks"
                )
        );
    }

    public void subirImagenPlatillo(@NonNull Uri fileUri, @NonNull OnImageUploadedListener listener) {
        if (!isFirebaseAvailable || firebaseStorage == null) {
            // Simulamos URL o fallback cuando Firebase Storage no está conectado
            Log.w(TAG, "Firebase Storage no disponible. Usando fallback de URL.");
            listener.onSuccess("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400");
            return;
        }

        String imageName = "platillos_fotos/" + UUID.randomUUID().toString() + ".jpg";
        StorageReference storageRef = firebaseStorage.getReference().child(imageName);

        storageRef.putFile(fileUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return storageRef.getDownloadUrl();
                })
                .addOnSuccessListener(downloadUri -> {
                    Log.d(TAG, "Imagen subida exitosamente a Firebase Storage: " + downloadUri.toString());
                    listener.onSuccess(downloadUri.toString());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error subiendo imagen a Firebase Storage", e);
                    listener.onError(e);
                });
    }

    public void crearOrden(Orden orden, OnOrderCallback onComplete) {
        String newId = (orden.getId() == null || orden.getId().isEmpty())
                ? "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
                : orden.getId();
        orden.setId(newId);
        orden.setTimestamp(System.currentTimeMillis());

        if (isFirebaseAvailable && firestore != null) {
            firestore.collection("ordenes")
                    .document(newId)
                    .set(orden)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Orden guardada en Firestore: " + newId);
                        if (onComplete != null) onComplete.onComplete(true, newId);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error guardando orden en Firestore", e);
                        addLocalOrden(orden);
                        if (onComplete != null) onComplete.onComplete(true, newId);
                    });
        } else {
            addLocalOrden(orden);
            if (onComplete != null) onComplete.onComplete(true, newId);
        }
    }

    private void addLocalOrden(Orden orden) {
        List<Orden> current = ordenesLiveData.getValue();
        List<Orden> newList = current != null ? new ArrayList<>(current) : new ArrayList<>();
        newList.add(0, orden);
        ordenesLiveData.setValue(newList);
    }

    public void actualizarEstatusOrden(String ordenId, String nuevoEstatus, OnResultCallback onComplete) {
        if (isFirebaseAvailable && firestore != null) {
            firestore.collection("ordenes")
                    .document(ordenId)
                    .update("estatus", nuevoEstatus)
                    .addOnSuccessListener(aVoid -> {
                        updateLocalOrdenStatus(ordenId, nuevoEstatus);
                        if (onComplete != null) onComplete.onComplete(true);
                    })
                    .addOnFailureListener(e -> {
                        updateLocalOrdenStatus(ordenId, nuevoEstatus);
                        if (onComplete != null) onComplete.onComplete(true);
                    });
        } else {
            updateLocalOrdenStatus(ordenId, nuevoEstatus);
            if (onComplete != null) onComplete.onComplete(true);
        }
    }

    private void updateLocalOrdenStatus(String ordenId, String nuevoEstatus) {
        List<Orden> current = ordenesLiveData.getValue();
        if (current == null) return;
        List<Orden> newList = new ArrayList<>();
        for (Orden orden : current) {
            if (orden.getId().equals(ordenId)) {
                orden.setEstatus(nuevoEstatus);
            }
            newList.add(orden);
        }
        ordenesLiveData.setValue(newList);
    }

    public void guardarMenuItem(MenuItem item, OnResultCallback onComplete) {
        String docId = (item.getId() == null || item.getId().isEmpty())
                ? "menu_" + System.currentTimeMillis()
                : item.getId();
        item.setId(docId);

        if (isFirebaseAvailable && firestore != null) {
            firestore.collection("menu_items")
                    .document(docId)
                    .set(item)
                    .addOnSuccessListener(aVoid -> {
                        updateLocalMenuItem(item);
                        if (onComplete != null) onComplete.onComplete(true);
                    })
                    .addOnFailureListener(e -> {
                        updateLocalMenuItem(item);
                        if (onComplete != null) onComplete.onComplete(true);
                    });
        } else {
            updateLocalMenuItem(item);
            if (onComplete != null) onComplete.onComplete(true);
        }
    }

    private void updateLocalMenuItem(MenuItem item) {
        List<MenuItem> current = menuItemsLiveData.getValue();
        List<MenuItem> list = current != null ? new ArrayList<>(current) : new ArrayList<>();
        int index = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(item.getId())) {
                index = i;
                break;
            }
        }
        if (index >= 0) {
            list.set(index, item);
        } else {
            list.add(item);
        }
        menuItemsLiveData.setValue(list);
    }

    public void eliminarMenuItem(String itemId, OnResultCallback onComplete) {
        if (isFirebaseAvailable && firestore != null) {
            firestore.collection("menu_items")
                    .document(itemId)
                    .delete()
                    .addOnCompleteListener(task -> {
                        deleteLocalMenuItem(itemId);
                        if (onComplete != null) onComplete.onComplete(true);
                    });
        } else {
            deleteLocalMenuItem(itemId);
            if (onComplete != null) onComplete.onComplete(true);
        }
    }

    private void deleteLocalMenuItem(String itemId) {
        List<MenuItem> current = menuItemsLiveData.getValue();
        if (current == null) return;
        List<MenuItem> newList = new ArrayList<>();
        for (MenuItem item : current) {
            if (!item.getId().equals(itemId)) {
                newList.add(item);
            }
        }
        menuItemsLiveData.setValue(newList);
    }
}
