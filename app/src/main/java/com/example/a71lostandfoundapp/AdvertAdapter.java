package com.example.a71lostandfoundapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdvertAdapter extends RecyclerView.Adapter<AdvertAdapter.AdvertViewHolder> {

    public interface OnAdvertClickListener {
        void onAdvertClicked(Advert advert);
    }

    private final OnAdvertClickListener listener;
    private final List<Advert> adverts = new ArrayList<>();

    public AdvertAdapter(OnAdvertClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Advert> items) {
        adverts.clear();
        adverts.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdvertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_advert_item, parent, false);
        return new AdvertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdvertViewHolder holder, int position) {
        Advert advert = adverts.get(position);
        holder.nameTextView.setText(advert.getName());
        holder.typeTextView.setText(holder.itemView.getContext().getString(R.string.type_with_date, advert.getType(), advert.getDateTime()));
        holder.categoryTextView.setText(holder.itemView.getContext().getString(R.string.category_prefix, advert.getCategory()));
        holder.itemView.setOnClickListener(v -> listener.onAdvertClicked(advert));
    }

    @Override
    public int getItemCount() {
        return adverts.size();
    }

    static class AdvertViewHolder extends RecyclerView.ViewHolder {
        final TextView nameTextView;
        final TextView typeTextView;
        final TextView categoryTextView;

        AdvertViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.advertNameTextView);
            typeTextView = itemView.findViewById(R.id.advertTypeTextView);
            categoryTextView = itemView.findViewById(R.id.advertCategoryTextView);
        }
    }
}

