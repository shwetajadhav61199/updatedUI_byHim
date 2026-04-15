package com.pasa.audioeffectstestapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SidebarAdapter extends RecyclerView.Adapter<SidebarAdapter.ViewHolder> {
    private List<Feature> features;
    private int selectedPosition = 0;
    private final OnFeatureClickListener listener;

    public interface OnFeatureClickListener { void onFeatureClick(int position, Feature feature); }

    public SidebarAdapter(List<Feature> features, OnFeatureClickListener listener) {
        this.features = features;
        this.listener = listener;
    }

    public void updateFeatures(List<Feature> newFeatures) {
        this.features = newFeatures;
        this.selectedPosition = 0;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sidebar_feature, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Feature feature = features.get(position);

        // Set the actual drawable icon
        holder.ivIcon.setImageResource(feature.iconRes);
        holder.tvFeatureName.setText(feature.name);
        holder.tvFeatureSub.setText(feature.sub);

        if (selectedPosition == position) {
            holder.sidebarItemLayout.setBackgroundResource(R.drawable.bg_sidebar_selected);
            holder.tvFeatureName.setTextColor(Color.WHITE);
            // Tint the icon blue when selected
            holder.ivIcon.setColorFilter(Color.parseColor("#58a6ff"));
        } else {
            holder.sidebarItemLayout.setBackgroundColor(Color.TRANSPARENT);
            holder.tvFeatureName.setTextColor(Color.parseColor("#aaaaaa"));
            // Reset icon to white when not selected
            holder.ivIcon.setColorFilter(Color.WHITE);
        }

        holder.itemView.setOnClickListener(v -> {
            int oldPos = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldPos);
            notifyItemChanged(selectedPosition);
            listener.onFeatureClick(selectedPosition, feature);
        });
    }

    @Override
    public int getItemCount() { return features.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        // Declare ivIcon as an ImageView
        ImageView ivIcon;
        TextView tvFeatureName, tvFeatureSub;
        LinearLayout sidebarItemLayout;

        public ViewHolder(View itemView) {
            super(itemView);
            // Link it to the ID from your XML
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvFeatureName = itemView.findViewById(R.id.tvFeatureName);
            tvFeatureSub = itemView.findViewById(R.id.tvFeatureSub);
            sidebarItemLayout = itemView.findViewById(R.id.sidebarItemLayout);
        }
    }
}
