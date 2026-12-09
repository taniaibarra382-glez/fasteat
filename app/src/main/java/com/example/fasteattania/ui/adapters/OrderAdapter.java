package com.example.fasteattania.ui.adapters;
import android.graphics.Color; import android.view.*; import androidx.annotation.NonNull; import androidx.recyclerview.widget.*;
import com.example.fasteattania.data.model.*; import com.example.fasteattania.databinding.ItemOrderCardBinding; import java.text.*; import java.util.*;
public class OrderAdapter extends ListAdapter<Orden,OrderAdapter.Holder>{
 public interface Action{void run(Orden o);} boolean kitchen; Action action;
 static final DiffUtil.ItemCallback<Orden> DIFF=new DiffUtil.ItemCallback<Orden>(){public boolean areItemsTheSame(@NonNull Orden a,@NonNull Orden b){return a.getId().equals(b.getId());}public boolean areContentsTheSame(@NonNull Orden a,@NonNull Orden b){return a.equals(b);}};
 public OrderAdapter(boolean k,Action a){super(DIFF);kitchen=k;action=a;}
 public Holder onCreateViewHolder(ViewGroup p,int t){return new Holder(ItemOrderCardBinding.inflate(LayoutInflater.from(p.getContext()),p,false));}
 public void onBindViewHolder(Holder h,int p){h.bind(getItem(p));}
 class Holder extends RecyclerView.ViewHolder{ItemOrderCardBinding b;Holder(ItemOrderCardBinding x){super(x.getRoot());b=x;}
 void bind(Orden o){b.tvOrderNum.setText("#"+o.getId());b.tvClienteNombre.setText("Cliente: "+o.getClienteNombre());b.tvTotal.setText(String.format(Locale.getDefault(),"$%.2f",o.getTotal()));b.tvTime.setText(new SimpleDateFormat("HH:mm - dd/MM",Locale.getDefault()).format(new Date(o.getTimestamp())));b.tvDistanceInfo.setText(String.format(Locale.getDefault(),"📍 %.2f km del campus",o.getDistanciaKm()));b.tvStatusBadge.setText(EstatusOrden.getDisplayName(o.getEstatus()));StringBuilder sb=new StringBuilder();for(OrderItem i:o.getItems())sb.append("• ").append(i.getCantidad()).append("x ").append(i.getNombre()).append(" ($").append(String.format(Locale.getDefault(),"%.2f",i.getSubtotal())).append(")\n");b.tvItemsSummary.setText(sb.toString());String next=EstatusOrden.getNextActionName(o.getEstatus());if(kitchen&&next!=null){b.btnAccionKitchen.setVisibility(View.VISIBLE);b.btnAccionKitchen.setText(next);b.btnAccionKitchen.setOnClickListener(v->action.run(o));}else b.btnAccionKitchen.setVisibility(View.GONE);}}
}
