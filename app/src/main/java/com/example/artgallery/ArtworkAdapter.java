package com.example.artgallery;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

public class ArtworkAdapter extends ListAdapter<Artwork, ArtworkAdapter.ViewHolder> {

    public interface OnArtworkListener {
        void onClick(Artwork artwork);
        void onLike(Artwork artwork);
    }

    private final OnArtworkListener listener;

    public ArtworkAdapter(OnArtworkListener listener) {
        super(new DiffUtil.ItemCallback<Artwork>() {
            @Override
            public boolean areItemsTheSame(@NonNull Artwork a, @NonNull Artwork b) {
                return a.id == b.id;
            }
            @Override
            public boolean areContentsTheSame(@NonNull Artwork a, @NonNull Artwork b) {
                return a.likeCount == b.likeCount && a.title.equals(b.title);
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artwork, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Artwork art = getItem(position);

        holder.tvTitle.setText(art.title);
        holder.tvArtist.setText("by " + art.artistName);
        holder.tvCategory.setText(art.category);
        holder.tvLikeCount.setText(art.likeCount + " likes");

        Glide.with(holder.ivArtwork.getContext())
                .load(art.imageUri)
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivArtwork);

        holder.itemView.setOnClickListener(v -> listener.onClick(art));
        holder.btnLike.setOnClickListener(v -> listener.onLike(art));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivArtwork;
        TextView tvTitle, tvArtist, tvCategory, tvLikeCount;
        Button btnLike;

        ViewHolder(View v) {
            super(v);
            ivArtwork   = v.findViewById(R.id.ivArtwork);
            tvTitle     = v.findViewById(R.id.tvArtTitle);
            tvArtist    = v.findViewById(R.id.tvArtArtist);
            tvCategory  = v.findViewById(R.id.tvArtCategory);
            tvLikeCount = v.findViewById(R.id.tvLikeCount);
            btnLike     = v.findViewById(R.id.btnLike);
        }
    }
}