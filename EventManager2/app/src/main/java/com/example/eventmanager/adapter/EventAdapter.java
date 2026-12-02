package com.example.eventmanager.adapter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanager.R;
import com.example.eventmanager.db.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventActionListener {
        void onEventClick(Event event);
        void onEditEvent(Event event);
        void onDeleteEvent(Event event);
    }

    private final Context context;
    private List<Event> eventList;
    private final OnEventActionListener listener;
    private final DatabaseHelper databaseHelper;

    public EventAdapter(Context context, List<Event> eventList, OnEventActionListener listener) {
        this.context = context;
        this.eventList = eventList != null ? eventList : new ArrayList<>();
        this.listener = listener;
        this.databaseHelper = new DatabaseHelper(context);
    }

    public void setEvents(List<Event> newEvents) {
        this.eventList = newEvents != null ? newEvents : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        int sessionsCount = databaseHelper.getSessionsCountForEvent(event.getId());
        holder.bind(event, sessionsCount, listener, context);
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        private final View cardEvent;
        private final TextView tvEventName;
        private final TextView tvEventStatus;
        private final TextView tvEventType;
        private final TextView tvSessionsCount;
        private final TextView tvEventDate;
        private final TextView tvEventLocation;
        private final TextView tvEventOrganiser;
        private final MaterialButton btnViewSessions;
        private final MaterialButton btnEdit;
        private final MaterialButton btnDelete;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            cardEvent = itemView.findViewById(R.id.cardEvent);
            tvEventName = itemView.findViewById(R.id.tvEventName);
            tvEventStatus = itemView.findViewById(R.id.tvEventStatus);
            tvEventType = itemView.findViewById(R.id.tvEventType);
            tvSessionsCount = itemView.findViewById(R.id.tvSessionsCount);
            tvEventDate = itemView.findViewById(R.id.tvEventDate);
            tvEventLocation = itemView.findViewById(R.id.tvEventLocation);
            tvEventOrganiser = itemView.findViewById(R.id.tvEventOrganiser);
            btnViewSessions = itemView.findViewById(R.id.btnViewSessions);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(final Event event, int sessionsCount, final OnEventActionListener listener, Context context) {
            tvEventName.setText(event.getName());
            tvEventDate.setText(event.getDate());
            tvEventLocation.setText(event.getLocation());
            tvEventOrganiser.setText("Organiser: " + event.getOrganiser());
            tvEventType.setText(event.getType());
            tvEventStatus.setText(event.getStatus());

            tvSessionsCount.setText(sessionsCount + (sessionsCount == 1 ? " Session" : " Sessions"));

            setupStatusBadge(event.getStatus(), context);

            View.OnClickListener openSessionsListener = v -> {
                if (listener != null) {
                    listener.onEventClick(event);
                }
            };

            cardEvent.setOnClickListener(openSessionsListener);
            btnViewSessions.setOnClickListener(openSessionsListener);

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditEvent(event);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteEvent(event);
                }
            });
        }

        private void setupStatusBadge(String status, Context context) {
            int textColor;
            int bgColor;

            if ("Completed".equalsIgnoreCase(status)) {
                textColor = ContextCompat.getColor(context, R.color.status_completed);
                bgColor = ContextCompat.getColor(context, R.color.status_completed_bg);
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                textColor = ContextCompat.getColor(context, R.color.status_cancelled);
                bgColor = ContextCompat.getColor(context, R.color.status_cancelled_bg);
            } else {
                textColor = ContextCompat.getColor(context, R.color.status_upcoming);
                bgColor = ContextCompat.getColor(context, R.color.status_upcoming_bg);
            }

            tvEventStatus.setTextColor(textColor);

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setCornerRadius(32f);
            drawable.setColor(bgColor);
            tvEventStatus.setBackground(drawable);
        }
    }
}
