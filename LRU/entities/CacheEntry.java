package LRU.entities;

import java.time.Instant;

public class CacheEntry<K,V> {
    K key;
    V val;

    Instant expiresAt;
    CacheEntry<K,V> prev;
    CacheEntry<K,V> next;

    public CacheEntry(K key, V value){
        this.key = key;
        this.val = value;
    }

    public CacheEntry(K key, V value, Instant expiresAt){
        this.key = key;
        this.val = value;
        this.expiresAt = expiresAt;
    }

    public K getKey() {
        return key;
    }

    public V getValue(){
        return val;
    }

    public void setVal(V val){
        this.val = val;
    }

    public boolean isExpired(){
        return expiresAt != null && expiresAt.isBefore(Instant.now());
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
