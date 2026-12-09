package com.example.fasteattania;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.*;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.fasteattania.data.model.*;
import com.example.fasteattania.data.repository.StudentAccountStore;
import com.example.fasteattania.databinding.ActivityMainBinding;
import com.example.fasteattania.notification.NotificationHelper;
import com.example.fasteattania.ui.adapters.*;
import com.example.fasteattania.ui.dialogs.AddMenuItemDialogFragment;
import com.example.fasteattania.ui.viewmodel.FastEatViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;
import java.util.*;

public class MainActivity extends AppCompatActivity {
 private ActivityMainBinding b; private FastEatViewModel vm; private MenuAdapter menuAdapter;
 private CartAdapter cartAdapter; private OrderAdapter studentOrders,kitchenOrders; private KitchenMenuAdapter kitchenMenu;
 private int tab=0; private String studentName="",studentEmail="";
 private StudentAccountStore accounts;
 @Override protected void onCreate(Bundle state){super.onCreate(state);b=ActivityMainBinding.inflate(getLayoutInflater());setContentView(b.getRoot());
  vm=new ViewModelProvider(this).get(FastEatViewModel.class);accounts=new StudentAccountStore(this);
  NotificationHelper.createNotificationChannel(this); requestPermissionsIfNeeded();
  b.recyclerViewMain.setLayoutManager(new LinearLayoutManager(this)); setupAdapters(); setupRole(); setupControls(); observe();
  showAccountDialog();
 }
 private void requestPermissionsIfNeeded(){if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(this,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},40);
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},41);}
 private void setupAdapters(){
  menuAdapter=new MenuAdapter(item->vm.addToCart(item));
  cartAdapter=new CartAdapter(i->vm.addToCart(new MenuItem(i.getMenuItemId(),i.getNombre(),"",i.getPrecioUnitario(),"",true,"Comidas")),i->vm.removeFromCart(i.getMenuItemId()),i->vm.deleteFromCart(i.getMenuItemId()));
  studentOrders=new OrderAdapter(false,o->{}); kitchenOrders=new OrderAdapter(true,o->vm.avanzarEstatusOrden(o));
  kitchenMenu=new KitchenMenuAdapter(i->vm.toggleDisponibilidadMenuItem(i),i->{i.setDisponible(true);vm.toggleDisponibilidadMenuItem(i);});
 }
 private void setupRole(){b.toggleRoleGroup.addOnButtonCheckedListener((g,id,checked)->{if(checked){if(id==R.id.btnRoleEstudiante){if(studentName.isEmpty()){showAccountDialog();return;}vm.setUserRole("Estudiante");}else vm.setUserRole("Cocina");}});b.toggleRoleGroup.check(R.id.btnRoleEstudiante);}
 private void setupControls(){
  b.switchSimulateGeo.setOnCheckedChangeListener((v,c)->vm.toggleSimulateLocation(c));
  b.fabAction.setOnClickListener(v->{if("Estudiante".equals(value(vm.getUserRole()))){TabLayout.Tab t=b.tabLayout.getTabAt(1);if(t!=null)t.select();}else new AddMenuItemDialogFragment((n,d,p,c)->vm.guardarNuevoMenuItem(n,d,p,c,null)).show(getSupportFragmentManager(),"addMenu");});
  b.btnEnviarPedido.setOnClickListener(v->vm.enviarPedido(studentName.isEmpty()?b.etClienteNombre.getText().toString():studentName));
 }
 private <T>T value(androidx.lifecycle.LiveData<T> live){return live.getValue();}
 private void observe(){
  vm.getUserRole().observe(this,this::setupTabs);
  vm.getMenuItems().observe(this,x->render());
  vm.getOrdenes().observe(this,x->render());
  vm.getCartMap().observe(this,x->render());
  vm.getSelectedCategory().observe(this,x->render());
  vm.getKitchenFilter().observe(this,x->render());
  vm.getGeofenceResult().observe(this,g->{if(g!=null){b.tvGeofenceStatus.setText(String.format(Locale.getDefault(),"📍 Ubicación: %.2f km",g.getDistanceKm()));render();}});
  vm.getToastEvent().observe(this,msg->{if(msg!=null&&!msg.isEmpty())Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();});
 }
 private void setupTabs(String role){
  b.tabLayout.removeAllTabs();tab=0;
  boolean student="Estudiante".equals(role);b.tvRoleSubtitle.setText(student?"Modo Estudiante • Pedidos Anticipados":"Modo Cocina • Panel de Comandas");b.cardGeofence.setVisibility(student?View.VISIBLE:View.GONE);
  if(student){b.tabLayout.addTab(b.tabLayout.newTab().setText("📜 Menú"));b.tabLayout.addTab(b.tabLayout.newTab().setText("🛒 Carrito"));b.tabLayout.addTab(b.tabLayout.newTab().setText("📦 Mis Pedidos"));chips(new String[]{"Todos","Desayunos","Comidas","Bebidas","Snacks"},true);}
  else{b.tabLayout.addTab(b.tabLayout.newTab().setText("📋 Comandas"));b.tabLayout.addTab(b.tabLayout.newTab().setText("⚙️ Gestionar Menú"));chips(new String[]{"Todos","Recibidos","Preparando","Listos","Entregados"},false);}
  b.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener(){public void onTabSelected(TabLayout.Tab t){tab=t.getPosition();render();}public void onTabUnselected(TabLayout.Tab t){}public void onTabReselected(TabLayout.Tab t){}});
  render();
 }
 private void chips(String[] labels,boolean student){b.chipGroupFilter.removeAllViews();for(int i=0;i<labels.length;i++){final String label=labels[i];Chip c=new Chip(this);c.setText(label);c.setCheckable(true);c.setChecked(i==0);c.setOnCheckedChangeListener((v,on)->{if(on){if(student)vm.setCategoryFilter(label);else vm.setKitchenFilter(label);}});b.chipGroupFilter.addView(c);}}
 private void render(){
  if(b==null||vm==null)return; boolean student="Estudiante".equals(value(vm.getUserRole()));List<MenuItem> menu=value(vm.getMenuItems());if(menu==null)menu=new ArrayList<>();
  List<Orden> orders=value(vm.getOrdenes());if(orders==null)orders=new ArrayList<>();
  Map<String,OrderItem> cart=value(vm.getCartMap());if(cart==null)cart=new HashMap<>();
  b.scrollCategoryFilter.setVisibility((student&&tab==0)||(!student&&tab==0)?View.VISIBLE:View.GONE);
  b.cardCartPanel.setVisibility(student&&tab==1?View.VISIBLE:View.GONE);
  b.fabAction.setVisibility((student&&tab==0)||(!student&&tab==1)?View.VISIBLE:View.GONE);
  if(student){
   if(tab==0){b.recyclerViewMain.setAdapter(menuAdapter);String cat=value(vm.getSelectedCategory());List<MenuItem> filtered=new ArrayList<>();for(MenuItem m:menu)if("Todos".equals(cat)||m.getCategoria().equalsIgnoreCase(cat))filtered.add(m);menuAdapter.submitList(filtered);empty(filtered.isEmpty(),"No hay platillos en esta categoría.");b.fabAction.setText("Ver Carrito ("+vm.getCartItemCount()+")");}
   else if(tab==1){b.recyclerViewMain.setAdapter(cartAdapter);cartAdapter.submitList(new ArrayList<>(cart.values()));b.tvCartTotalPanel.setText(String.format(Locale.getDefault(),"$%.2f",vm.getCartTotal()));boolean geo=value(vm.getGeofenceResult())!=null&&value(vm.getGeofenceResult()).isWithinGeofence();b.btnEnviarPedido.setEnabled(!cart.isEmpty()&&geo);b.btnEnviarPedido.setText(!geo?"⚠️ Fuera de Rango (< 3 km)":cart.isEmpty()?"🛒 Carrito Vacío":"🚀 Confirmar y Enviar Pedido a Cafetería");empty(cart.isEmpty(),"Tu carrito está vacío.");}
   else{b.recyclerViewMain.setAdapter(studentOrders);studentOrders.submitList(orders);empty(orders.isEmpty(),"No tienes pedidos realizados aún.");}
  }else{
   if(tab==0){b.recyclerViewMain.setAdapter(kitchenOrders);String f=value(vm.getKitchenFilter());List<Orden> filtered=new ArrayList<>();for(Orden o:orders){String st=o.getEstatus();boolean ok="Todos".equals(f)||("Recibidos".equals(f)&&EstatusOrden.RECIBIDO.equalsIgnoreCase(st))||("Preparando".equals(f)&&EstatusOrden.PREPARANDO.equalsIgnoreCase(st))||("Listos".equals(f)&&EstatusOrden.LISTO.equalsIgnoreCase(st))||("Entregados".equals(f)&&EstatusOrden.ENTREGADO.equalsIgnoreCase(st));if(ok)filtered.add(o);}kitchenOrders.submitList(filtered);empty(filtered.isEmpty(),"No hay comandas en esta sección.");}
   else{b.recyclerViewMain.setAdapter(kitchenMenu);kitchenMenu.submitList(menu);empty(menu.isEmpty(),"No hay platillos en el menú.");b.fabAction.setText("+ Agregar Platillo");}
  }
 }
 private void empty(boolean show,String msg){b.tvEmptyState.setText(msg);b.tvEmptyState.setVisibility(show?View.VISIBLE:View.GONE);}
 private void showAccountDialog(){
  LinearLayout box=new LinearLayout(this);box.setPadding(48,16,48,0);box.setOrientation(LinearLayout.VERTICAL);
  EditText email=field("Correo electrónico");EditText pass=field("Contraseña");box.addView(email);box.addView(pass);
  new AlertDialog.Builder(this).setTitle("FastEat • Acceso de alumno").setMessage("Inicia sesión o crea tu cuenta para realizar pedidos.").setView(box)
   .setPositiveButton("Iniciar sesión",(d,w)->{String n=accounts.login(email.getText().toString(),pass.getText().toString());if(n==null){Toast.makeText(this,"Correo o contraseña incorrectos",Toast.LENGTH_LONG).show();showAccountDialog();}else{studentName=n;studentEmail=email.getText().toString();b.etClienteNombre.setText(n);vm.setUserRole("Estudiante");}})
   .setNeutralButton("Registrarme",(d,w)->showRegisterDialog()).setNegativeButton("Continuar como cocina",(d,w)->vm.setUserRole("Cocina")).setCancelable(false).show();
 }
 private EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);return e;}
 private void showRegisterDialog(){
  LinearLayout box=new LinearLayout(this);box.setPadding(48,8,48,0);box.setOrientation(LinearLayout.VERTICAL);
  EditText name=field("Nombre completo"),id=field("Matrícula"),email=field("Correo electrónico"),pass=field("Contraseña (mínimo 6 caracteres)");
  box.addView(name);box.addView(id);box.addView(email);box.addView(pass);
  new AlertDialog.Builder(this).setTitle("Registro de alumno").setView(box).setPositiveButton("Crear cuenta",(d,w)->{
   String n=name.getText().toString().trim(),m=id.getText().toString().trim(),em=email.getText().toString().trim(),pw=pass.getText().toString();
   if(n.isEmpty()||m.isEmpty()||em.isEmpty()||!accounts.register(n,m,em,pw)){Toast.makeText(this,"Verifica tus datos. El correo puede estar registrado o la contraseña ser corta.",Toast.LENGTH_LONG).show();showRegisterDialog();}
   else{studentName=n;studentEmail=em;b.etClienteNombre.setText(n);vm.setUserRole("Estudiante");Toast.makeText(this,"Cuenta creada correctamente",Toast.LENGTH_SHORT).show();}
  }).setNegativeButton("Cancelar",(d,w)->showAccountDialog()).show();
 }
}
