
package com.quimsoft.kspos;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class Adaptador_tabla extends RecyclerView.Adapter<Adaptador_tabla.PeliculasViewHolder> {

    private Context mCtx;
    private List<BD_Tabla> tabla;
    private List<BD_Tabla> datostabla;


    public List<BD_Tabla> getDatostabla() {
        return datostabla;
    }
    public interface OnTextUpdateListener {
        void onTextUpdated(int position);
    }

    private OnTextUpdateListener textUpdateListener;

    public void setTextUpdateListener(OnTextUpdateListener listener) {
        this.textUpdateListener = listener;
    }


    public Adaptador_tabla(Context mCtx, List<BD_Tabla> tabla){

        this.mCtx = mCtx;
        this.tabla = tabla;

    }

    @NonNull
    @Override
    public PeliculasViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.item_tabla, parent, false);
        return new PeliculasViewHolder(view);
    }



    @Override
    public void onBindViewHolder(final PeliculasViewHolder holder, @SuppressLint("RecyclerView") final int position) {

        BD_Tabla bd_tabla = tabla.get(position);
        holder.col0.setVisibility(View.GONE);
        holder.col1.setVisibility(View.GONE);
        holder.col2.setVisibility(View.GONE);
        holder.col3.setVisibility(View.GONE);
        holder.col4.setVisibility(View.GONE);
        holder.col5.setVisibility(View.GONE);

        int visibleColumns = 0;

        if (!bd_tabla.getCol0().isEmpty()) {
            holder.col0.setVisibility(View.VISIBLE);
            holder.col0.setText(bd_tabla.getCol0());
            visibleColumns++;
        }

        if (!bd_tabla.getCol1().isEmpty()) {
            holder.col1.setVisibility(View.VISIBLE);
            holder.col1.setText(bd_tabla.getCol1());
            visibleColumns++;
        }

        if (!bd_tabla.getCol2().isEmpty()) {
            holder.col2.setVisibility(View.VISIBLE);
            holder.col2.setText(bd_tabla.getCol2());
            visibleColumns++;
        }

        if (!bd_tabla.getCol3().isEmpty()) {
            holder.col3.setVisibility(View.VISIBLE);
            holder.col3.setText(bd_tabla.getCol3());
            visibleColumns++;
        }

        if (!bd_tabla.getCol4().isEmpty()) {
            holder.col4.setVisibility(View.VISIBLE);
            holder.col4.setText(bd_tabla.getCol4());
            visibleColumns++;
        }

        if (!bd_tabla.getCol5().isEmpty()) {
            holder.col5.setVisibility(View.VISIBLE);
            holder.col5.setText(bd_tabla.getCol5());
            visibleColumns++;
        }

        // Adjust weights
        if (visibleColumns > 0) {
            float weight = 5f / visibleColumns;
            if (holder.col0.getVisibility() == View.VISIBLE) {
                ((LinearLayout.LayoutParams) holder.col0.getLayoutParams()).weight = weight;
            }
            if (holder.col1.getVisibility() == View.VISIBLE) {
                ((LinearLayout.LayoutParams) holder.col1.getLayoutParams()).weight = weight;
            }
            if (holder.col2.getVisibility() == View.VISIBLE) {
                ((LinearLayout.LayoutParams) holder.col2.getLayoutParams()).weight = weight;
            }
            if (holder.col3.getVisibility() == View.VISIBLE) {
                ((LinearLayout.LayoutParams) holder.col3.getLayoutParams()).weight = weight;
            }
            if (holder.col4.getVisibility() == View.VISIBLE) {
                ((LinearLayout.LayoutParams) holder.col4.getLayoutParams()).weight = weight;
            }
            if (holder.col5.getVisibility() == View.VISIBLE) {
                ((LinearLayout.LayoutParams) holder.col5.getLayoutParams()).weight = weight;
            }
        }

        if (position == getItemCount() - 1) {
            ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) holder.layoutJugadores.getLayoutParams();
            layoutParams.bottomMargin = dpToPx(5); // Convertir 100dp a píxeles
            holder.layoutJugadores.setLayoutParams(layoutParams);
        } else {
            // Restablecer el margen inferior si no es el último elemento
            ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) holder.layoutJugadores.getLayoutParams();
            layoutParams.bottomMargin = dpToPx(0); // Convertir 10dp a píxeles
            holder.layoutJugadores.setLayoutParams(layoutParams);
        }

    }

    private int dpToPx(int dp) {
        float density = mCtx.getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }


    @Override
    public int getItemCount() {
      return tabla.size();

    }
    public class PeliculasViewHolder extends RecyclerView.ViewHolder {
        TextView col1 , col2 , col3 , col4 , col5 , col0 ;
        LinearLayout layoutJugadores ;

        public PeliculasViewHolder(final View itemView) {
            super(itemView);
            col1 = itemView.findViewById(R.id.col1);
            col2 = itemView.findViewById(R.id.col2);
            col3 = itemView.findViewById(R.id.col3);
            col4 = itemView.findViewById(R.id.col4);
            col5 = itemView.findViewById(R.id.col5);
            col0 = itemView.findViewById(R.id.col0);
            layoutJugadores = itemView.findViewById(R.id.layoutJugadores);
        }
    }

}
