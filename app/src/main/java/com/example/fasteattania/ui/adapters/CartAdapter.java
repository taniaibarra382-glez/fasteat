package com.example.fasteattania.ui.adapters;
import android.view.*; import androidx.annotation.NonNull; import androidx.recyclerview.widget.*;
import com.example.fasteattania.data.model.OrderItem; import com.example.fasteattania.databinding.ItemCartRowBinding; import java.util.*;
public class CartAdapter extends ListAdapter<OrderItem,CartAdapter.Holder>{
 public interface Action { void run(OrderItem item); }
 private final Action add,minus,delete;
 public CartAdapter(Action a,Action m,Action d){super(DIFF);add=a;minus=m;delete=d;}
 static final DiffUtil.ItemCallback<OrderItem> DIFF=new DiffUtil.ItemCallback<OrderItem>(){public boolean areItemsTheSame(@NonNull OrderItem a,@NonNull OrderItem b){return a.getMenuItemId().equals(b.getMenuItemId());} public boolean areContentsTheSame(@NonNull OrderItem a,@NonNull OrderItem b){return a.equals(b);}};
 public Holder onCreateViewHolder(ViewGroup p,int t){return new Holder(ItemCartRowBinding.inflate(LayoutInflater.from(p.getContext()),p,false));}
 public void onBindViewHolder(Holder h,int p){h.bind(getItem(p));}
 class Holder extends RecyclerView.ViewHolder{ItemCartRowBinding b; Holder(ItemCartRowBinding x){super(x.getRoot());b=x;} void bind(OrderItem i){b.tvCartNombre.setText(i.getNombre());b.tvCartPrecioUnitario.setText(String.format(Locale.getDefault(),"$%.2f c/u",i.getPrecioUnitario()));b.tvCartCantidad.setText(""+i.getCantidad());b.tvCartSubtotal.setText(String.format(Locale.getDefault(),"$%.2f",i.getSubtotal()));b.btnSumar.setOnClickListener(v->add.run(i));b.btnRestar.setOnClickListener(v->minus.run(i));b.btnEliminar.setOnClickListener(v->delete.run(i));}}
}
