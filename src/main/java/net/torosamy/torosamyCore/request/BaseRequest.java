package net.torosamy.torosamyCore.request;

import org.bukkit.entity.Player;

public abstract class BaseRequest {
    protected final Player sender;
    
    protected final Player receiver;
    
    protected final int timeoutSeconds;
    
    protected final long createTime;
    
    public BaseRequest(Player sender, Player receiver, int timeoutSeconds) {
        this.sender = sender;
        this.receiver = receiver;
        this.timeoutSeconds = timeoutSeconds;
        this.createTime = System.currentTimeMillis();
    }
    
    public boolean isMember(String username) {
        return sender.getName().equals(username) || receiver.getName().equals(username);
    }
    
    public boolean isSender(String username) {
        return sender.getName().equals(username);
    }

    public boolean isReceiver(String username) {
        return receiver.getName().equals(username);
    }

    public boolean isExpired() {
        return (System.currentTimeMillis() - createTime) / 1000 >= timeoutSeconds;
    }

    public abstract void onAccept();

    public abstract void onAutoCancel();
    
    public abstract void onManualCancel();
    
    public abstract void onDeny();
    // 发送成功
    public abstract void onSend();
    // 禁止反向发送
    public abstract void onReverseRequestRefused();
    // 禁止再次发送
    public abstract void onDuplicateRequestRefused();
    // 当向自己发送
    public abstract void onSendSelf();

    public String getKey() {
        Class<? extends BaseRequest> clazz = this.getClass();

        return clazz.getName() + ":" + sender.getName() + ":" + receiver.getName();
    }

    public String getReverseKey() {
        Class<? extends BaseRequest> clazz = this.getClass();

        return clazz.getName() + ":" + receiver.getName() + ":" + sender.getName();
    }
}