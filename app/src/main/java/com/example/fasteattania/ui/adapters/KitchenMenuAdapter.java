package com.example.fasteattania.ui.adapters;
import android.view.*;import androidx.annotation.NonNull;import androidx.recyclerview.widget.*;import com.example.fasteattania.data.model.MenuItem;import com.example.fasteattania.databinding.ItemKitchenMenuBinding;import java.util.*;
public class KitchenMenuAdapter extends ListAdapter<MenuItem,KitchenMenuAdapter.Holder>{
 public interface Action{void run(MenuItem i);} Action toggle,delete;
 static final DiffUtil.ItemCallback<MenuItem> DIFF=new DiffUtil.ItemCallback<MenuItem>(){public boolean areItemsTheSame(@NonNull MenuItem a,@NonNull MenuItem b){return a.getId().equals(b.getId());}public boolean areContentsTheSame(@NonNull MenuItem a,@NonNull MenuItem b){return a.equals(b);}};
 public KitchenMenuAdapter(Action t,Action d){super(DIFF);toggle=t;delete=d;}
 public Holder onCreateViewHolder(ViewGroup p,int t){return new Holder(ItemKitchenMenuBinding.inflate(LayoutInflater.from(p.getContext()),p,false));}public void onBindViewHolder(Holder h,int p){h.bind(getItem(p));}
 class Holder extends RecyclerView.ViewHolder{ItemKitchenMenuBinding b;Holder(ItemKitchenMenuBinding x){super(x.getRoot());b=x;}void bind(MenuItem i){b.tvKitchenMenuNombre.setText(i.getNombre());b.tvKitchenMenuCatPrecio.setText(String.format(Locale.getDefault(),"%s • $%.2f",i.getCategoria(),i.getPrecio()));b.switchDisponibilidad.setOnCheckedChangeListener(null);b.switchDisponibilidad.setChecked(i.isDisponible());b.switchDisponibilidad.setOnCheckedChangeListener((v,c)->toggle.run(i));b.btnEliminarItem.setOnClickListener(v->delete.run(i));}}
}
