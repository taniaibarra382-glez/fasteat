package com.example.fasteattania.ui.dialogs;
import android.app.Dialog;import android.os.Bundle;import android.widget.ArrayAdapter;import androidx.annotation.NonNull;import androidx.appcompat.app.AlertDialog;import androidx.fragment.app.DialogFragment;import com.example.fasteattania.databinding.DialogAddMenuItemBinding;
public class AddMenuItemDialogFragment extends DialogFragment{
 public interface Save{void save(String n,String d,double p,String c);} private final Save save;
 public AddMenuItemDialogFragment(Save s){save=s;}
 @NonNull public Dialog onCreateDialog(Bundle state){DialogAddMenuItemBinding b=DialogAddMenuItemBinding.inflate(getLayoutInflater());String[] cats={"Desayunos","Comidas","Bebidas","Snacks"};b.actvCategoria.setAdapter(new ArrayAdapter<>(requireContext(),android.R.layout.simple_dropdown_item_1line,cats));return new AlertDialog.Builder(requireContext()).setView(b.getRoot()).setPositiveButton("Guardar",(d,w)->{String n=b.etNombre.getText().toString().trim(),desc=b.etDescripcion.getText().toString().trim(),c=b.actvCategoria.getText().toString().trim();double p=0;try{p=Double.parseDouble(b.etPrecio.getText().toString());}catch(Exception ignored){}if(!n.isEmpty()&&p>0)save.save(n,desc,p,c.isEmpty()?"Comidas":c);}).setNegativeButton("Cancelar",null).create();}
}
