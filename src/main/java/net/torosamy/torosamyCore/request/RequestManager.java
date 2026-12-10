package net.torosamy.torosamyCore.request;

import org.bukkit.scheduler.BukkitRunnable;
import java.util.*;

public class RequestManager extends BukkitRunnable {
    private static final RequestManager instance = new RequestManager();
    // ClassName:senderName
    private final Map<String, BaseRequest> requests = new HashMap<>();

    public <T extends BaseRequest> T getRequestBySenderName(String senderName, Class<T> clazz) {
        BaseRequest request = requests.get(BaseRequest.buildKey(senderName, clazz));

        if (clazz.isInstance(request)) {
            return clazz.cast(request);
        }
        return null;
    }

    public <T extends BaseRequest> T getRequestByReceiverName(String receiverName, Class<T> clazz) {
        for (BaseRequest request : requests.values()) {
            if (request.isReceiver(receiverName) && clazz.isInstance(request)) {
                return clazz.cast(request);
            }
        }
        return null;
    }


    public <T extends BaseRequest> List<T> getRequestsByReceiverName(String receiverName, Class<T> clazz) {
        Objects.requireNonNull(clazz, "type");

        List<T> result = new ArrayList<>();

        for (BaseRequest request : requests.values()) {
            if (request.isExpired() || !request.isReceiver(receiverName) || !clazz.isInstance(request)) {
                continue;
            }
            result.add(clazz.cast(request));
        }

        return result;
    }

    public <T extends BaseRequest> List<T> getRequestsBySenderName(String senderName, Class<T> clazz) {
        Objects.requireNonNull(clazz, "type");

        List<T> result = new ArrayList<>();

        for (BaseRequest request : requests.values()) {
            if (request.isExpired() || !request.isSender(senderName) || !clazz.isInstance(request)) {
                continue;
            }
            result.add(clazz.cast(request));
        }

        return result;
    }

    private boolean clearByRequest(BaseRequest request) {
        return requests.remove(request.getKey()) != null;
    }

    public boolean clearByName(String username) {
        return requests.entrySet().removeIf(it-> it.getValue().isMember(username));
    }

    public <T extends BaseRequest> void clearRequest(Class<T> type) {
        Objects.requireNonNull(type, "type");
        requests.entrySet().removeIf(entry -> type.isInstance(entry.getValue()));
    }

    public boolean clearByName(String username, Class<? extends BaseRequest> clazz) {
        return requests.entrySet().removeIf(it-> 
                it.getValue().isMember(username) && it.getValue().getFullClassName().equals(clazz.getName())
        );
    }

    public boolean clearBySenderName(String senderName, Class<? extends BaseRequest> clazz) {
        return requests.remove(BaseRequest.buildKey(senderName, clazz)) != null;
    }

    public boolean clearByReceiverName(String receiverName, Class<? extends BaseRequest> clazz) {
        return requests.entrySet().removeIf(it -> 
            it.getValue().isReceiver(receiverName) && it.getValue().getFullClassName().equals(clazz.getName())
        );
    }
    
    private RequestManager() {}
    
    public static RequestManager getInstance() {
        return instance;
    }

    public <T extends BaseRequest> boolean sendRequest(BaseRequest newRequest, Class<T> type) {
        return sendRequest(newRequest, type, false);
    }
    
    public <T extends BaseRequest> boolean sendRequest(BaseRequest newRequest, Class<T> type, boolean forceSend) {
        String newKey = newRequest.getKey();

        Objects.requireNonNull(type, "type");

        for (BaseRequest request : requests.values()) {
            if (request.sender.getName().equals(newRequest.receiver.getName()) &&
                request.receiver.getName().equals(newRequest.sender.getName()) &&
                type.isInstance(request)) {
                newRequest.onSendFailedByReceiverSent();
                return false;
            }
        }


        BaseRequest oldRequest = requests.get(newKey);
        
        if (oldRequest == null) {
            requests.put(newKey, newRequest);
            newRequest.onSend();            
            return true;
        }

        // 同一个玩家向新的玩家发送请求
        if (!oldRequest.isReceiver(newRequest.receiver.getName())) {
            newRequest.onSendFailedByRepeat();
            return false;
        }

        // 还是向原来的玩家发送请求
        newRequest.onTryToSendSame();
        
        if (!forceSend) {
            return false;
        }
        
        requests.put(newKey, newRequest);
        newRequest.onSend();
        return false;
    }


    public boolean acceptRequest(BaseRequest request) {
        String key = request.getKey();

        if (requests.remove(key) == null) {
            return false;
        }
        
        request.onAccept();
        return true;
    }

    public boolean denyRequest(BaseRequest request) {
        String key = request.getKey();

        if (requests.remove(key) == null) {
            return false;
        }

        request.onDeny();
        return true;
    }
    
    public boolean cancelRequest(BaseRequest request) {
        String key = request.getKey();

        if (requests.remove(key) == null) {
            return false;
        }

        request.onManualCancel();
        return true;
    }
    
    @Override
    public void run() {
        requests.entrySet().removeIf(it-> {
            if (!it.getValue().isExpired()) {
                return false;
            }
            it.getValue().onAutoCancel();
            return true;
        });
    }
}