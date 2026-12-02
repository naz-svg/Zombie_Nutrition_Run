package com.example.zombienutritionrun;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.MyViewHolder> {

    List<PlayerProfile> playerList;
    OnPlayerClickListener listener;
    OnPlayerDeleteListener deleteListener;
    private PlayerProfile selectedPlayer;

    public interface OnPlayerClickListener {
        void onClick(PlayerProfile player);
    }

    public interface OnPlayerDeleteListener{
        void onDelete(PlayerProfile player);
    }

    public void setSelectedPlayer(PlayerProfile player) {

        selectedPlayer = player;
        notifyDataSetChanged();
    }

    public PlayerAdapter(List<PlayerProfile> playerList,
                         OnPlayerClickListener listener,
                         OnPlayerDeleteListener deleteListener) {
        this.playerList = playerList;
        this.listener = listener;
        this.deleteListener = deleteListener;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player, parent, false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {

        PlayerProfile player = playerList.get(position);

        holder.name.setText(player.name);
        holder.score.setText(
                "Highscore: " + player.highscore
        );

        if(selectedPlayer != null &&
                selectedPlayer.playerId.equals(player.playerId)) {

            holder.itemView.setBackgroundResource(
                    R.drawable.selected_player_bg
            );

        } else {

            holder.itemView.setBackgroundResource(
                    android.R.color.transparent
            );
        }

        holder.itemView.setOnClickListener(v ->
                listener.onClick(player));

        holder.btnDelete.setOnClickListener(v ->
                deleteListener.onDelete(player));
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView name, score;
        ImageButton btnDelete;
        CardView playerCard;

        public MyViewHolder(View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.txtName);
            score = itemView.findViewById(R.id.txtScore);

            btnDelete =
                    itemView.findViewById(
                            R.id.btnDelete
                    );
        }
    }
}