package com.example.artgallery;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CommentAdapter extends ListAdapter<Comment, CommentAdapter.ViewHolder> {

    public CommentAdapter() {
        super(new DiffUtil.ItemCallback<Comment>() {
            @Override
            public boolean areItemsTheSame(@NonNull Comment a, @NonNull Comment b) {
                return a.id == b.id;
            }
            @Override
            public boolean areContentsTheSame(@NonNull Comment a, @NonNull Comment b) {
                return a.text.equals(b.text);
            }
        });
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment c = getItem(position);
        holder.tvAuthor.setText(c.authorName);
        holder.tvText.setText(c.text);
        holder.tvDate.setText(new SimpleDateFormat("MMM d, yyyy",
                Locale.getDefault()).format(new Date(c.dateMillis)));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvText, tvDate;
        ViewHolder(View v) {
            super(v);
            tvAuthor = v.findViewById(R.id.tvCommentAuthor);
            tvText   = v.findViewById(R.id.tvCommentText);
            tvDate   = v.findViewById(R.id.tvCommentDate);
        }
    }
}