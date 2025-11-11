package mx.edu.isc.tesoem.damd_ajvvp2p1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import DTO.DatosDTO;

public class DatosAdapter extends RecyclerView.Adapter<DatosAdapter.DatosViewHolder> {

    private List<DatosDTO> datosList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public DatosAdapter(List<DatosDTO> datosList, OnItemClickListener listener) {
        this.datosList = datosList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DatosViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_card, parent, false);
        return new DatosViewHolder(v, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull DatosViewHolder holder, int position) {
        DatosDTO dato = datosList.get(position);
        holder.tvId.setText("ID: " + dato.getId());
        holder.tvNombre.setText(dato.getNombre());
        holder.tvEdad.setText("Edad: " + dato.getEdad());
        holder.tvCorreo.setText(dato.getCorreo());
        holder.tvTelefono.setText(dato.getTelefono());
    }

    @Override
    public int getItemCount() {
        return datosList.size();
    }

    public static class DatosViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvId, tvNombre, tvEdad, tvCorreo, tvTelefono;

        public DatosViewHolder(@NonNull View itemView, OnItemClickListener listener) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvId = itemView.findViewById(R.id.tvCardId);
            tvNombre = itemView.findViewById(R.id.tvCardNombre);
            tvEdad = itemView.findViewById(R.id.tvCardEdad);
            tvCorreo = itemView.findViewById(R.id.tvCardCorreo);
            tvTelefono = itemView.findViewById(R.id.tvCardTelefono);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onItemClick(position);
                    }
                }
            });
        }
    }
}