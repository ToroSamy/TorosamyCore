package net.torosamy.torosamyCore.request;

import net.torosamy.torosamyCore.TorosamyCore;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.NonNull;

import java.util.*;

public class RequestManager extends BukkitRunnable {
    private static BukkitTask instance = null;
    // <ClassName:senderName:receiverName, request>
    private static final Map<String, BaseRequest> requests = new HashMap<>();

    private RequestManager() {}

    public static void start() {
        if (instance == null || instance.isCancelled()) {
            instance = new RequestManager().runTaskTimer(TorosamyCore.Companion.getInstance(), 0L, 20L);
        }
    }

    public static @NonNull <T extends BaseRequest> List<T> getRequestsBySender(@NonNull Player sender, Class<T> type) {
        Objects.requireNonNull(type, "type");

        String name = sender.getName();

        return requests.values().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .filter(it -> it.isSender(name))
                .toList();
    }


    public static @NonNull <T extends BaseRequest> List<T> getRequestsByReceiver(@NonNull Player receiver, Class<T> type) {
        Objects.requireNonNull(type, "type");

        String name = receiver.getName();

        return requests.values().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .filter(it -> it.isReceiver(name))
                .toList();
    }

    public static <T extends BaseRequest> void clear(Class<T> type) {
        Objects.requireNonNull(type, "type");

        requests.entrySet().stream()
                .filter(it -> type.isInstance(it.getValue()))
                .map(Map.Entry::getKey)
                .toList()
                .forEach(requests::remove);
    }

    public static void clearByName(String username) {
        requests.entrySet().removeIf(it-> it.getValue().isMember(username));
    }

    public static <T extends BaseRequest> void clearByName(String nameA, String nameB, Class<T> type) {
        Objects.requireNonNull(type, "type");

        String keyA = type.getName() + ":" + nameA + ":" + nameB;
        String keyB = type.getName() + ":" + nameB + ":" + nameA;
        requests.remove(keyA);
        requests.remove(keyB);
    }

    public static <T extends BaseRequest> void clearByName(String username, Class<T> type) {
        Objects.requireNonNull(type, "type");

        requests.entrySet().removeIf(it->
                it.getValue().isMember(username) && type.isInstance(it.getValue())
        );
    }

    public static <T extends BaseRequest> boolean sendRequest(T newRequest) {
        return sendRequest(newRequest, true, true);
    }


    public static <T extends BaseRequest> boolean sendRequest(T newRequest, boolean duplicate, boolean reverse) {
        // 向自己发送
        if (newRequest.sender.getName().equals(newRequest.receiver.getName())) {
            newRequest.onSendSelf();
            return false;
        }


        // 如果禁止反向并且是反向: 拒绝
        if (!reverse && requests.containsKey(newRequest.getReverseKey())) {
            newRequest.onReverseRequestRefused();
            return false;
        }
        // 如果允许反向并且是反向: 正常处理


        // 如果禁止重复并且是重复: 拒绝
        if (!duplicate && requests.containsKey(newRequest.getKey())) {
            newRequest.onDuplicateRequestRefused();
            return false;
        }

        // 如果允许重复: 覆盖并发送新请求
        BaseRequest oldRequest = requests.get(newRequest.getKey());
        if (oldRequest == null) {
            requests.put(newRequest.getKey(), newRequest);
            newRequest.onSend();
            return true;
        }

        requests.put(newRequest.getKey(), newRequest);
        newRequest.onSend();
        return true;
    }


    public static <T extends BaseRequest> boolean acceptRequest(String receiverName, String senderName, Class<T> type) {
        Objects.requireNonNull(type, "type");

        String key = type.getName() + ":" + senderName + ":" + receiverName;

        BaseRequest request = requests.remove(key);

        if (request == null) {
            return false;
        }

        if (request.isExpired()) {
            request.onAutoCancel();
            requests.remove(key);
            return false;
        }
        
        request.onAccept();
        return true;
    }

    public static <T extends BaseRequest> boolean denyRequest(String receiverName, String senderName, Class<T> type) {
        Objects.requireNonNull(type, "type");

        String key = type.getName() + ":" + senderName + ":" + receiverName;

        BaseRequest request = requests.remove(key);

        if (request == null) {
            return false;
        }

        if (request.isExpired()) {
            request.onAutoCancel();
            requests.remove(key);
            return false;
        }

        request.onDeny();
        return true;
    }
    
    public static <T extends BaseRequest> boolean cancelRequest(String receiverName, String senderName, Class<T> type) {
        Objects.requireNonNull(type, "type");

        String key = type.getName() + ":" + senderName + ":" + receiverName;

        BaseRequest request = requests.remove(key);

        if (request == null) {
            return false;
        }

        if (request.isExpired()) {
            request.onAutoCancel();
            requests.remove(key);
            return false;
        }

        request.onManualCancel();
        return true;
    }
    
    @Override
    public void run() {
        requests.entrySet().stream()
                .filter(it -> it.getValue().isExpired())
                .map(Map.Entry::getKey)
                .toList()
                .forEach(requests::remove);
    }
}