package ai.kuadro.manel.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import ai.kuadro.manel.R;
import ai.kuadro.manel.models.Message;

/**
 * RecyclerView adapter for chat messages
 * Handles user and assistant message bubbles
 */
public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private static final int VIEW_TYPE_USER_MESSAGE = 1;
    private static final int VIEW_TYPE_ASSISTANT_MESSAGE = 2;
    
    private List<Message> messages;
    
    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }
    
    @Override
    public int getItemViewType(int position) {
        Message message = messages.get(position);
        return message.isFromUser() ? VIEW_TYPE_USER_MESSAGE : VIEW_TYPE_ASSISTANT_MESSAGE;
    }
    
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        if (viewType == VIEW_TYPE_USER_MESSAGE) {
            View view = inflater.inflate(R.layout.item_message_user, parent, false);
            return new UserMessageViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_message_assistant, parent, false);
            return new AssistantMessageViewHolder(view);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messages.get(position);
        
        if (holder instanceof UserMessageViewHolder) {
            ((UserMessageViewHolder) holder).bind(message);
        } else if (holder instanceof AssistantMessageViewHolder) {
            ((AssistantMessageViewHolder) holder).bind(message);
        }
    }
    
    @Override
    public int getItemCount() {
        return messages.size();
    }
    
    /**
     * ViewHolder for user messages (right side)
     */
    static class UserMessageViewHolder extends RecyclerView.ViewHolder {
        private TextView textMessage;
        private TextView textTime;
        
        public UserMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.text_message);
            textTime = itemView.findViewById(R.id.text_time);
        }
        
        public void bind(Message message) {
            textMessage.setText(message.getContent());
            textTime.setText(message.getFormattedTime());
        }
    }
    
    /**
     * ViewHolder for assistant messages (left side)
     */
    static class AssistantMessageViewHolder extends RecyclerView.ViewHolder {
        private TextView textMessage;
        private TextView textTime;
        
        public AssistantMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.text_message);
            textTime = itemView.findViewById(R.id.text_time);
        }
        
        public void bind(Message message) {
            textMessage.setText(message.getContent());
            textTime.setText(message.getFormattedTime());
            
            // Change appearance for error messages
            if (message.isError()) {
                textMessage.setTextColor(itemView.getContext().getColor(R.color.error_color));
                itemView.setBackgroundResource(R.drawable.bg_message_error);
            } else {
                textMessage.setTextColor(itemView.getContext().getColor(R.color.text_primary));
                itemView.setBackgroundResource(R.drawable.bg_message_assistant);
            }
        }
    }
    
    /**
     * Add new message and notify adapter
     */
    public void addMessage(Message message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }
    
    /**
     * Clear all messages
     */
    public void clearMessages() {
        int size = messages.size();
        messages.clear();
        notifyItemRangeRemoved(0, size);
    }
    
    /**
     * Update message at position
     */
    public void updateMessage(int position, Message message) {
        if (position >= 0 && position < messages.size()) {
            messages.set(position, message);
            notifyItemChanged(position);
        }
    }
}