package com.example.eventmanager.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanager.R;
import com.example.eventmanager.model.Session;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {

    public interface OnSessionActionListener {
        void onEditSession(Session session);
        void onDeleteSession(Session session);
    }

    private final Context context;
    private List<Session> sessionList;
    private final OnSessionActionListener listener;

    public SessionAdapter(Context context, List<Session> sessionList, OnSessionActionListener listener) {
        this.context = context;
        this.sessionList = sessionList != null ? sessionList : new ArrayList<>();
        this.listener = listener;
    }

    public void setSessions(List<Session> newSessions) {
        this.sessionList = newSessions != null ? newSessions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = sessionList.get(position);
        holder.bind(session, listener);
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    static class SessionViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvSessionName;
        private final TextView tvSessionType;
        private final TextView tvSessionTime;
        private final TextView tvSessionRoom;
        private final TextView tvSessionSpeaker;
        private final TextView tvSessionDescription;
        private final MaterialButton btnEditSession;
        private final MaterialButton btnDeleteSession;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSessionName = itemView.findViewById(R.id.tvSessionName);
            tvSessionType = itemView.findViewById(R.id.tvSessionType);
            tvSessionTime = itemView.findViewById(R.id.tvSessionTime);
            tvSessionRoom = itemView.findViewById(R.id.tvSessionRoom);
            tvSessionSpeaker = itemView.findViewById(R.id.tvSessionSpeaker);
            tvSessionDescription = itemView.findViewById(R.id.tvSessionDescription);
            btnEditSession = itemView.findViewById(R.id.btnEditSession);
            btnDeleteSession = itemView.findViewById(R.id.btnDeleteSession);
        }

        public void bind(final Session session, final OnSessionActionListener listener) {
            tvSessionName.setText(session.getName());
            tvSessionType.setText(session.getType());
            tvSessionTime.setText(session.getTime());

            if (!TextUtils.isEmpty(session.getRoom())) {
                tvSessionRoom.setVisibility(View.VISIBLE);
                tvSessionRoom.setText("Room: " + session.getRoom());
            } else {
                tvSessionRoom.setVisibility(View.GONE);
            }

            if (!TextUtils.isEmpty(session.getSpeaker())) {
                tvSessionSpeaker.setVisibility(View.VISIBLE);
                tvSessionSpeaker.setText("Speaker: " + session.getSpeaker());
            } else {
                tvSessionSpeaker.setVisibility(View.GONE);
            }

            if (!TextUtils.isEmpty(session.getDescription())) {
                tvSessionDescription.setVisibility(View.VISIBLE);
                tvSessionDescription.setText(session.getDescription());
            } else {
                tvSessionDescription.setVisibility(View.GONE);
            }

            btnEditSession.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditSession(session);
                }
            });

            btnDeleteSession.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteSession(session);
                }
            });
        }
    }
}
